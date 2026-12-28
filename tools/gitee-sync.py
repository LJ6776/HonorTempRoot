#!/usr/bin/env python3
"""同步 HonorTempRoot 到码云 Gitee：推送 main 分支+tags，并把 GitHub 发行版同步为 Gitee 发行版附件。

用法（环境变量）：
  GITEE_TOKEN    Gitee 私人令牌（设置→私人令牌，projects/releases 权限）
  GITEE_REPO     例如 LJ67/HonorTempRoot（默认值；Gitee 上的 owner/repo）
  GITHUB_TOKEN   可选（提高 GitHub API 限额）
  GH_REPO        可选，默认 LJ6776/HonorTempRoot

  python3 tools/gitee-sync.py --code
  python3 tools/gitee-sync.py --release v2.61
  python3 tools/gitee-sync.py --code --release v2.61

注意：Gitee 发行版同名附件不会覆盖，脚本会先删除同名旧附件再上传。
"""
import argparse
import json
import os
import subprocess
import sys
import urllib.parse
import urllib.request

GITHUB_API = "https://api.github.com"
GITEE_API = "https://gitee.com/api/v5"


def env(name, default=""):
    return os.environ.get(name, default).strip()


def log(msg):
    print(msg, flush=True)


def run(cmd, envs=None):
    e = os.environ.copy()
    if envs:
        e.update(envs)
    p = subprocess.run(cmd, env=e)
    if p.returncode != 0:
        raise SystemExit("命令失败: " + " ".join(cmd[:3]))


def http(method, url, headers=None, data=None, timeout=60):
    req = urllib.request.Request(url, data=data, method=method)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    with urllib.request.urlopen(req, timeout=timeout) as r:
        body = r.read()
        ctype = r.headers.get("Content-Type", "")
        return r.status, body, ctype


def gh_json(path):
    headers = {"Accept": "application/vnd.github+json", "User-Agent": "HonorTempRoot-sync"}
    tok = env("GITHUB_TOKEN")
    if tok:
        headers["Authorization"] = "Bearer " + tok
    st, body, _ = http("GET", GITHUB_API + path, headers=headers)
    return json.loads(body.decode("utf-8"))


def gitee_json(method, path, token, payload=None):
    if payload is None:
        payload = {}
    payload = dict(payload)
    payload["access_token"] = token
    if method == "GET":
        url = GITEE_API + path + "?" + urllib.parse.urlencode(payload)
        st, body, _ = http("GET", url, headers={"User-Agent": "HonorTempRoot-sync"})
    else:
        body_bytes = urllib.parse.urlencode(payload).encode("utf-8")
        req = urllib.request.Request(GITEE_API + path, data=body_bytes, method=method)
        req.add_header("Content-Type", "application/x-www-form-urlencoded")
        req.add_header("User-Agent", "HonorTempRoot-sync")
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                body = r.read()
        except urllib.error.HTTPError as e:
            body = e.read()
            if e.code in (200, 201, 204):
                return None
            raise SystemExit("Gitee %s %s -> HTTP %s %s" % (method, path, e.code, body[:300]))
        else:
            return json.loads(body.decode("utf-8")) if body else None
        return None
    return json.loads(body.decode("utf-8")) if body else None


def sync_code(token, repo):
    log("推送代码到 Gitee: " + repo)
    url = "https://oauth2:%s@gitee.com/%s.git" % (token, repo)
    run(["git", "push", url, "HEAD:main", "--force"])
    run(["git", "push", url, "--tags", "--force"])


def upload_asset(token, repo, release_id, name, url):
    log("上传附件 " + name)
    # delete same-name old attachments first (Gitee keeps duplicates and serves the first)
    try:
        old = gitee_json("GET", "/repos/%s/releases/%s/attach_files" % (repo, release_id), token) or []
        for a in old:
            if a.get("name") == name or a.get("title") == name:
                fid = a.get("id")
                if fid:
                    try:
                        gitee_json("DELETE", "/repos/%s/releases/%s/attach_files/%s"
                                   % (repo, release_id, fid), token)
                    except SystemExit:
                        pass
    except SystemExit:
        pass
    local_dir = env("LOCAL_ASSET_DIR")
    data = None
    if local_dir:
        import os.path
        lp = os.path.join(local_dir, name)
        if os.path.isfile(lp):
            log("  使用本地附件 " + lp)
            with open(lp, "rb") as f:
                data = f.read()
    if data is None:
        headers = {"User-Agent": "HonorTempRoot-sync"}
        st, data, _ = http("GET", url, headers=headers, timeout=600)
        if st != 200:
            raise SystemExit("下载 GitHub 附件失败 HTTP %s: %s" % (st, name))
    boundary = "----HonorTempRootBoundary7MA4YWxkTrZu0gW"
    parts = []
    parts.append(("--" + boundary + "\r\n").encode())
    parts.append(('Content-Disposition: form-data; name="access_token"\r\n\r\n' + token + "\r\n").encode())
    parts.append(("--" + boundary + "\r\n").encode())
    parts.append(('Content-Disposition: form-data; name="file"; filename="%s"\r\n' % name).encode())
    parts.append(b"Content-Type: application/octet-stream\r\n\r\n")
    parts.append(data)
    parts.append(("\r\n--" + boundary + "--\r\n").encode())
    body = b"".join(parts)
    req = urllib.request.Request(
        GITEE_API + "/repos/%s/releases/%s/attach_files" % (repo, release_id),
        data=body, method="POST")
    req.add_header("Content-Type", "multipart/form-data; boundary=" + boundary)
    req.add_header("User-Agent", "HonorTempRoot-sync")
    try:
        with urllib.request.urlopen(req, timeout=600) as r:
            log("  附件上传 OK: " + name + " (HTTP %s)" % r.status)
    except urllib.error.HTTPError as e:
        raise SystemExit("上传附件失败 %s: HTTP %s %s" % (name, e.code, e.read()[:300]))


def sync_release(token, repo, tag):
    log("同步发行版到 Gitee: " + tag)
    gh_repo = env("GH_REPO", "LJ6776/HonorTempRoot")
    rel = gh_json("/repos/%s/releases/tags/%s" % (gh_repo, tag))
    name = rel.get("name") or tag
    body = rel.get("body") or ""
    # find existing gitee release
    existing = None
    try:
        existing = gitee_json("GET", "/repos/%s/releases/tags/%s" % (repo, tag), token)
    except SystemExit:
        existing = None
    if existing:
        rid = existing.get("id")
        log("  已存在发行版 id=%s，更新说明" % rid)
        try:
            gitee_json("PATCH", "/repos/%s/releases/%s" % (repo, rid), token,
                       {"name": name, "body": body})
        except SystemExit as e:
            log("  更新说明失败（忽略）: %s" % e)
    else:
        created = gitee_json("POST", "/repos/%s/releases" % repo, token, {
            "tag_name": tag,
            "name": name,
            "body": body,
            "target_commitish": "main",
            "prerelease": bool(rel.get("prerelease")),
        })
        rid = created.get("id")
        log("  已创建发行版 id=%s" % rid)
    for a in rel.get("assets", []):
        an = a.get("name")
        au = a.get("browser_download_url")
        if not an or not au:
            continue
        upload_asset(token, repo, rid, an, au)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--code", action="store_true", help="推送 main 与 tags")
    ap.add_argument("--release", default="", help="同步该 tag 的发行版与附件")
    args = ap.parse_args()
    token = env("GITEE_TOKEN")
    repo = env("GITEE_REPO", "LJ67/HonorTempRoot")
    if not token or not repo:
        log("缺少 GITEE_TOKEN / GITEE_REPO，跳过同步（在本机可读取 ~/.config/gitee/token）")
        return 0
    if args.code:
        sync_code(token, repo)
    if args.release:
        sync_release(token, repo, args.release)
    return 0


if __name__ == "__main__":
    sys.exit(main())

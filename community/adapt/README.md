# 适配贡献目录

本目录由 HonorTempRoot APP 自动上传：用户在本机适配（自助适配）并提权成功后、同意分享时，会把 profile.json、ko-syms.txt、adapt-info.json 打包（base64(gzip(tar))）作为 txt 文件上传到 community/adapt/。

解码：把文件保存为 bundle.b64，然后 base64 -d bundle.b64 | tar xz

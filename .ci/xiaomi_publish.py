#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""小米应用商店「自动发布接口」推送脚本(GitHub Actions 用,也可本地调试)。

协议依据:小米澎湃OS开发者平台《应用自动发布接口操作指南》(pId=1134),
并严格对齐官方 Example.py 的签名实现:
  * RequestData:JSON 字符串;其 MD5 参与 SIG,且必须与 POST 提交的字符串完全一致;
  * SIG:{"sig":[{name,hash},...],"password":私钥} 明文 JSON,
        用小米分配的 X.509 公钥证书做 RSA/PKCS1_v1_5 分段加密(分段=模长-11),
        密文按顺序拼接后转小写十六进制;
  * 更新应用:synchroType=1,必传 apk + icon 文件;appInfo 只传最小字段,
        避免覆盖商店里人工维护的 desc/brief/关键词等内容。

用法:
  python3 xiaomi_publish.py push     # 推送 APK 更新(synchroType=1)
  python3 xiaomi_publish.py query    # 查询商店内本账号应用信息(校验凭据/签名)
  python3 xiaomi_publish.py selftest # 离线自检:自签证书加解密往返,验证签名实现

环境变量:
  XIAOMI_DEV_USER        开发者站登录邮箱
  XIAOMI_DEV_PRIVKEY     接口访问密码(管理中心私钥;重置私钥会使其失效)
  XIAOMI_DEV_PUBKEY_PEM  管理中心下载的公钥证书 PEM 内容(或文件路径,以 / 开头)
  XIAOMI_APK             APK 路径(push 必填)
  XIAOMI_ICON            512x512 图标路径(push 必填)
  XIAOMI_APP_NAME        应用名称,默认「溃结日常记录」
  XIAOMI_PKG             包名,默认 com.ucdaily
  XIAOMI_VERSION_NAME    版本名(可选,默认取 APK;CI 里由 tag 注入)
  XIAOMI_UPDATE_DESC     更新说明(可选,默认「vX.Y.Z 版本更新」)

依赖:pip install pycryptodome cryptography requests
注意:接口无沙箱环境;query 只读安全,push 会真实提交审核。
"""
import hashlib
import json
import os
import sys

import requests
from Crypto.Cipher import PKCS1_v1_5
from Crypto.PublicKey import RSA
from cryptography.hazmat.backends import default_backend
from cryptography.hazmat.primitives import serialization
from cryptography.x509 import load_pem_x509_certificate

BASE = "https://api.developer.xiaomi.com/devupload"


def _pubkey_bytes() -> bytes:
    pem = os.environ.get("XIAOMI_DEV_PUBKEY_PEM", "")
    if not pem:
        sys.exit("缺少环境变量 XIAOMI_DEV_PUBKEY_PEM(小米管理中心公钥证书 PEM 内容或文件路径)")
    if pem.startswith("/"):
        with open(pem, "rb") as f:
            return f.read()
    return pem.encode("utf-8")


def encrypt_by_public_key(text: str) -> str:
    """X.509 证书取公钥 → PKCS1_v1_5 分段加密 → 小写 hex(对齐官方示例)。

    官方示例固定 1024bit/128 分组;此处按公钥实际模长自动分段(兼容未来 2048bit)。
    """
    cert = load_pem_x509_certificate(_pubkey_bytes(), default_backend())
    pk_pem = cert.public_key().public_bytes(
        encoding=serialization.Encoding.PEM,
        format=serialization.PublicFormat.PKCS1,
    )
    rsa_key = RSA.importKey(pk_pem)
    cipher = PKCS1_v1_5.new(rsa_key)
    block = rsa_key.size_in_bytes()          # 128 for 1024-bit
    seg = block - 11                        # PKCS1 v1.5 填充开销
    data = text.encode("utf-8")
    out = bytearray()
    for i in range(0, len(data), seg):
        out += cipher.encrypt(data[i:i + seg])
    return out.hex()


def md5_str(s: str) -> str:
    return hashlib.md5(s.encode("utf-8")).hexdigest()


def md5_file(path: str) -> str:
    with open(path, "rb") as f:
        return hashlib.md5(f.read()).hexdigest()


def build_sig(request_data_str: str, files: dict) -> str:
    """files: 表单字段名 -> 本地路径;sig 顺序 = RequestData, apk, icon, screenshots…"""
    sig = {"sig": [{"name": "RequestData", "hash": md5_str(request_data_str)}],
           "password": os.environ.get("XIAOMI_DEV_PRIVKEY", "")}
    for name, path in files.items():
        sig["sig"].append({"name": name, "hash": md5_file(path)})
    return encrypt_by_public_key(json.dumps(sig))


def post(endpoint: str, request_data: dict, files: dict | None = None):
    rd_str = json.dumps(request_data)  # MD5 与提交共用同一字符串
    sig = build_sig(rd_str, files or {})
    form = {"RequestData": rd_str, "SIG": sig}
    fs = {k: (os.path.basename(v), open(v, "rb")) for k, v in (files or {}).items()}
    try:
        r = requests.post(f"{BASE}{endpoint}", data=form, files=fs, timeout=300)
        print(f"HTTP {r.status_code}: {r.text}")
        try:
            return json.loads(r.text).get("result") == 0
        except ValueError:
            return False
    finally:
        for _, fh in fs.values():
            fh.close()


def cmd_query():
    rd = {"packageName": os.environ.get("XIAOMI_PKG", "com.ucdaily"),
          "userName": os.environ.get("XIAOMI_DEV_USER", "")}
    ok = post("/dev/query", rd)
    sys.exit(0 if ok else 1)


def cmd_push():
    apk = os.environ.get("XIAOMI_APK", "")
    icon = os.environ.get("XIAOMI_ICON", "")
    if not (apk and os.path.isfile(apk)):
        sys.exit(f"XIAOMI_APK 未设置或文件不存在: {apk!r}")
    if not (icon and os.path.isfile(icon)):
        sys.exit(f"XIAOMI_ICON 未设置或文件不存在: {icon!r}")
    ver = os.environ.get("XIAOMI_VERSION_NAME", "")
    desc = os.environ.get("XIAOMI_UPDATE_DESC") or (f"v{ver} 版本更新" if ver else "版本更新")
    app_info = {
        "appName": os.environ.get("XIAOMI_APP_NAME", "溃结日常记录"),
        "packageName": os.environ.get("XIAOMI_PKG", "com.ucdaily"),
        "updateDesc": desc,
    }
    if ver:
        app_info["versionName"] = ver
    rd = {
        "userName": os.environ.get("XIAOMI_DEV_USER", ""),
        "appInfo": json.dumps(app_info),  # 文档要求 appInfo 为 JSON 字符串
        "synchroType": 1,                 # 1 = 更新包
    }
    ok = post("/dev/push", rd, files={"apk": apk, "icon": icon})
    print("推送成功,等待小米审核;上架后商店会自动向用户显示\"更新\"(应用零网络,更新触达由商店完成)"
          if ok else "推送失败,请对照文档『常见错误码』排查")
    sys.exit(0 if ok else 1)


def cmd_selftest():
    """离线验证加密实现:自签 X.509 证书 → 加密 sig → 用配对私钥解密往返。"""
    from Crypto.Cipher import PKCS1_OAEP  # noqa: F401 (仅确认可导入)
    from cryptography.hazmat.primitives.asymmetric import rsa as crsa
    from cryptography.hazmat.primitives import hashes
    from cryptography import x509
    from cryptography.x509.oid import NameOID
    import datetime

    key = crsa.generate_private_key(public_exponent=65537, key_size=1024)
    subject = issuer = x509.Name([x509.NameAttribute(NameOID.COMMON_NAME, "selftest")])
    cert = (x509.CertificateBuilder().subject_name(subject).issuer_name(issuer)
            .public_key(key.public_key())
            .serial_number(x509.random_serial_number())
            .not_valid_before(datetime.datetime.utcnow())
            .not_valid_after(datetime.datetime.utcnow() + datetime.timedelta(days=1))
            .sign(key, hashes.SHA256()))
    pem = cert.public_bytes(serialization.Encoding.PEM)

    os.environ.setdefault("XIAOMI_DEV_PRIVKEY", "test-key")
    # 临时指向自签证书
    global _pubkey_bytes
    orig = _pubkey_bytes
    _pubkey_bytes = lambda: pem  # noqa: E731
    try:
        sig_plain = json.dumps({"sig": [{"name": "RequestData", "hash": "0" * 32}],
                                "password": "test-key"})
        enc_hex = encrypt_by_public_key(sig_plain)
        # 用私钥分段解密,验证与明文一致
        data = bytes.fromhex(enc_hex)
        dec = bytearray()
        priv = RSA.import_key(key.private_bytes(
            serialization.Encoding.PEM,
            serialization.PrivateFormat.TraditionalOpenSSL,
            serialization.NoEncryption()))
        c = PKCS1_v1_5.new(priv)
        for i in range(0, len(data), priv.size_in_bytes()):
            chunk = c.decrypt(data[i:i + priv.size_in_bytes()], None)
            if chunk is None:
                raise RuntimeError("decrypt failed")
            dec += chunk
        assert dec.decode("utf-8") == sig_plain, "roundtrip mismatch"
        print(f"selftest OK: {len(sig_plain)} 字节明文 → {len(data)} 字节密文,往返一致")
    finally:
        _pubkey_bytes = orig


if __name__ == "__main__":
    mode = sys.argv[1] if len(sys.argv) > 1 else "push"
    {"push": cmd_push, "query": cmd_query, "selftest": cmd_selftest}[mode]()

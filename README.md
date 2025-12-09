# Keycloak WebAuthn Admin Resource

这是一个 Keycloak SPI 扩展，提供了一个自定义的 Admin REST API 端点，允许管理员直接为用户注册 WebAuthn 凭据（如 Passkey 或安全密钥）。

## 接口说明

该扩展通过 `AdminRealmResourceProvider` 注册，位于 Keycloak Admin API 路径下。

### 1. 接口地址 (Endpoint)

- **HTTP 方法**: `POST`
- **URL**: `http://<keycloak-host>/admin/realms/<realm-name>/aoba-webauthn/credentials`

**路径解析：**

- `/admin/realms/<realm-name>`: Keycloak Admin API 标准前缀
- `/aoba-webauthn`: Provider ID
- `/credentials`: 资源路径

### 2. 认证 (Authentication)

调用此 API 需要管理员权限。

- **Header**: `Authorization: Bearer <access_token>`
- **权限要求**: 调用者必须拥有目标 Realm 的 `manage-users` 权限。

### 3. 请求体 (Request Body)

请求体为 JSON 格式：

| 字段名                       | 类型   | 必填 | 说明                                                |
| :--------------------------- | :----- | :--- | :-------------------------------------------------- |
| `userId`                     | String | 是   | 目标用户的 ID (UUID)                                |
| `aaguid`                     | String | 是   | 认证器的 AAGUID                                     |
| `credentialId`               | String | 是   | Base64 编码的凭据 ID                                |
| `attestationStatement`       | String | 是   | Base64 编码的验证声明                               |
| `credentialPublicKey`        | String | 是   | Base64 编码的公钥                                   |
| `counter`                    | Number | 是   | 签名计数器                                          |
| `attestationStatementFormat` | String | 是   | 验证声明格式 (如 "packed", "none")                  |
| `credentialType`             | String | 否   | 默认为 `webauthn-2fa`，可选 `webauthn-passwordless` |
| `credentialLabel`            | String | 否   | 凭据显示名称                                        |
| `transports`                 | Array  | 否   | 传输方式 (如 `["usb", "nfc"]`)                      |

### 4. 调用示例 (cURL)

```bash
curl -X POST 'http://localhost:8080/admin/realms/myrealm/aoba-webauthn/credentials' \
  -H 'Authorization: Bearer <YOUR_ADMIN_ACCESS_TOKEN>' \
  -H 'Content-Type: application/json' \
  -d '{
    "userId": "f5b0d8c2-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
    "aaguid": "00000000-0000-0000-0000-000000000000",
    "credentialId": "Base64EncodedCredentialId...",
    "attestationStatement": "Base64EncodedAttestation...",
    "credentialPublicKey": "Base64EncodedPublicKey...",
    "counter": 0,
    "attestationStatementFormat": "none",
    "credentialLabel": "My Security Key",
    "credentialType": "webauthn-passwordless",
    "transports": ["usb"]
}'
```

## 部署步骤

1.  **打包**:
    ```bash
    mvn clean package
    ```
2.  **安装**:
    将生成的 JAR 文件 (位于 `target/` 目录下) 复制到 Keycloak 的 `providers/` 目录中。
3.  **重启**:
    重启 Keycloak 服务器。

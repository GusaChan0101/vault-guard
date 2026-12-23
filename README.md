# VaultGuard

[English](#english) | [Português](#português)

---

## English

A local password manager desktop application built with Java 17 and JavaFX 21. All data is stored encrypted on your machine — no cloud, no account required.

### Features

- AES-256-GCM encryption with a unique IV per entry
- Master password derived via PBKDF2WithHmacSHA256 (310,000 iterations — OWASP 2023)
- Password never stored in plain text; vault locked until master password is provided
- Password generator with configurable character sets (guarantees the exact requested length and at least one char of each selected type)
- Clipboard auto-clear after 30 seconds
- Search across title, username, and URL
- Dark theme UI
- Vault folder (`~/.vaultguard`) restricted to the owner (chmod 700) on POSIX systems
- Master password wiped from memory right after the key is derived (`PBEKeySpec.clearPassword()`)
- Maven Wrapper (`./mvnw`) included — builds with no system-wide Maven install

### Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| UI | JavaFX 21 |
| Database | SQLite (WAL mode) |
| Crypto | AES-256-GCM, PBKDF2WithHmacSHA256 |
| Logging | SLF4J + Logback |
| Tests | JUnit 5 |
| Build | Maven |
| CI | GitHub Actions |

### Security Architecture

```
Master Password
      │
      ▼
PBKDF2 (salt, 310k iterations)
      │
      ▼
  Session Key (in-memory only, cleared on lock)
      │
      ├──▶ Encrypt each vault entry password (AES-256-GCM, random IV)
      └──▶ Verification token (decrypt known string to confirm key)
```

The master password is never stored anywhere. On first run, a verification token is created by encrypting a known string with the derived key. On subsequent unlocks, the key is re-derived and the token is decrypted — if it matches, the password is correct.

### Running

```bash
# Requires Java 17 and Maven

git clone https://github.com/GusaChan0101/vault-guard.git
cd vault-guard
mvn javafx:run
```

The vault database is stored at `~/.vaultguard/vault.db`.

### Running Tests

```bash
mvn test
```

---

## Português

Gerenciador de senhas local para desktop, construído com Java 17 e JavaFX 21. Todos os dados ficam criptografados na sua máquina — sem nuvem, sem cadastro.

### Funcionalidades

- Criptografia AES-256-GCM com IV único por entrada
- Senha mestra derivada via PBKDF2WithHmacSHA256 (310.000 iterações — OWASP 2023)
- Senha nunca armazenada em texto claro; cofre bloqueado até fornecer a senha mestra
- Gerador de senhas com conjuntos de caracteres configuráveis (garante o comprimento exato pedido e ao menos um caractere de cada tipo selecionado)
- Limpeza automática da área de transferência após 30 segundos
- Busca por título, usuário e URL
- Interface com tema escuro
- Pasta do cofre (`~/.vaultguard`) restrita ao dono (chmod 700) em sistemas POSIX
- Senha mestra apagada da memória logo após derivar a chave (`PBEKeySpec.clearPassword()`)
- Maven Wrapper (`./mvnw`) incluído — compila sem Maven instalado globalmente

### Arquitetura de Segurança

```
Senha Mestra
      │
      ▼
PBKDF2 (salt, 310k iterações)
      │
      ▼
  Chave de Sessão (apenas em memória, limpa ao bloquear)
      │
      ├──▶ Criptografa cada senha do cofre (AES-256-GCM, IV aleatório)
      └──▶ Token de verificação (descriptografa string conhecida para validar chave)
```

A senha mestra nunca é armazenada em lugar nenhum. Na primeira execução, um token de verificação é criado cifrando uma string conhecida com a chave derivada. Nos desbloqueios seguintes, a chave é re-derivada e o token é descriptografado — se coincidir, a senha está correta.

### Como executar

```bash
# Requer Java 17 e Maven

git clone https://github.com/GusaChan0101/vault-guard.git
cd vault-guard
mvn javafx:run
```

O banco de dados fica em `~/.vaultguard/vault.db`.

### Testes

```bash
mvn test
```

## Licenca

MIT. Veja [LICENSE](LICENSE).

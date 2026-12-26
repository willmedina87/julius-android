# Checklist de Publicação na Google Play Store — Julius (`com.willmedina.julius`)

Este guia reúne os passos manuais finais para gerar sua chave de assinatura oficial, conectar o Firebase ao novo `applicationId`, gerar o `.aab` assinado no GitHub Actions e enviar o aplicativo **Julius** para revisão na Google Play Console.

---

## 1. Gerar a Chave de Upload (Upload Keystore)

Execute o comando abaixo no seu computador local (**guarde o arquivo `.jks` e as senhas em um cofre de senhas seguro** — nunca versione no Git!):

```bash
keytool -genkeypair -v \
  -keystore julius-upload-keystore.jks \
  -alias julius-upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Anote o **SHA-1** e o **SHA-256** da sua chave de upload (você precisará deles no Firebase):

```bash
keytool -list -v -keystore julius-upload-keystore.jks -alias julius-upload
```

Gere a versão Base64 para o GitHub Actions:

```bash
# Linux / macOS
base64 -w 0 julius-upload-keystore.jks > keystore.b64.txt

# Windows (PowerShell)
[Convert]::ToBase64String([IO.File]::ReadAllBytes("julius-upload-keystore.jks")) | Set-Content keystore.b64.txt
```

---

## 2. Registrar `com.willmedina.julius` no Firebase Console

1. Acesse o [Firebase Console](https://console.firebase.google.com/) e abra seu projeto (ou crie um novo projeto de produção).
2. Clique em **Adicionar app → Android**.
3. Informe exatamente o nome do pacote: **`com.willmedina.julius`**.
4. Adicione a impressão digital **SHA-1** gerada no passo 1.
   - *Importante:* depois de criar o app na Google Play Console e ativar o **Play App Signing**, volte ao Firebase e adicione também o **SHA-1 da Chave de Assinatura do App** exibido em *Configuração → Integridade do app*. Isso garante que o Login com Google funcione para quem baixar o app pela Play Store.
5. Em **Authentication → Sign-in method**, confirme que **Google** está ativado.
6. Em **Firestore Database**, crie/confirme o banco `(default)` (ou atualize `firestore_database_id` em `app/src/main/res/values/cloud_config.xml` se usar banco nomeado) e publique as regras de `firestore.rules`.
7. Baixe o novo arquivo **`google-services.json`**.

---

## 3. Cadastrar Secrets no GitHub Actions (`julius-android`)

No repositório **`willmedina87/julius-android`**, acesse **Settings → Secrets and variables → Actions → New repository secret** e crie os **5 secrets**:

| Nome do Secret | Valor |
|---|---|
| `GOOGLE_SERVICES_JSON` | Conteúdo completo do novo `google-services.json` |
| `UPLOAD_KEYSTORE_BASE64` | Conteúdo do arquivo `keystore.b64.txt` (sem quebras extras) |
| `UPLOAD_STORE_PASSWORD` | Senha da keystore definida no `keytool` |
| `UPLOAD_KEY_ALIAS` | Alias da chave (ex.: `julius-upload`) |
| `UPLOAD_KEY_PASSWORD` | Senha da chave (normalmente igual à `storePassword`) |

Após cadastrar os 5 secrets, vá em **Actions → Build Release (AAB + APK) - Julius → Run workflow**. Ao finalizar, baixe:
- **`Julius-PlayStore-AAB`** (`Julius.aab`) → para enviar à Google Play Console;
- **`Julius-Release-APK`** (`Julius.apk`) → para instalar e testar diretamente no seu celular.

---

## 4. Publicar a Política de Privacidade em URL Pública (HTTPS)

1. Publique o conteúdo de `docs/privacy-policy.md` como página web HTTPS pública (ex.: **Cloudflare Pages** ou **Firebase Hosting** gratuitos — recomendados se o repositório continuar privado).
2. Caso a URL final seja diferente de `https://willmedina87.github.io/julius-android/privacy-policy.html`, atualize `PRIVACY_POLICY_URL` e `SUPPORT_EMAIL` em `app/src/main/java/com/willmedina/julius/util/AppLegalConfig.kt`.
3. Informe essa mesma URL no Google Play Console em **Conteúdo do app → Política de Privacidade**.

---

## 5. Preencher Segurança dos Dados (Data Safety) no Play Console

Respostas recomendadas com base na implementação atual do Julius:

- **O app coleta ou compartilha algum dos tipos de dados obrigatórios do usuário?** → **Sim** *(coleta opcionalmente ao fazer login Google; não compartilha com terceiros)*.
- **Os dados são criptografados em trânsito?** → **Sim** (HTTPS/TLS via Firebase).
- **Os usuários podem solicitar a exclusão dos dados?** → **Sim** *(in-app em Mais → Sincronizar → Zona de Privacidade da Conta, além do e-mail informado na Política de Privacidade)*.
- **Dados coletados (todos marcados como "Opcional — o app funciona offline", "Coletados", "NÃO compartilhados"):**
  - *Informações pessoais → Nome* (Finalidade: Funcionalidade do app / Gerenciamento de conta)
  - *Informações pessoais → Endereço de e-mail* (Finalidade: Funcionalidade do app / Gerenciamento de conta)
  - *Informações pessoais → IDs de usuário* (Finalidade: Funcionalidade do app / Gerenciamento de conta)
  - *Informações financeiras → Outras informações financeiras* (Lançamentos/contas sincronizados no Firestore)

*(Lembrando: o texto bruto das notificações bancárias é processado 100% no dispositivo e não é enviado para servidores externos.)*

---

## 6. Justificativa de `NotificationListenerService` na Revisão

Caso o Play Console solicite declaração ou vídeo de demonstração da permissão **Acesso a notificações**:

- **Resumo pronto:** *"O Julius utiliza o `NotificationListenerService` (100% opcional e ativado apenas após aceite do Aviso em Destaque) exclusivamente para detectar notificações de compras e Pix dos bancos brasileiros selecionados pelo usuário e sugerir lançamentos na fila local de revisão. Nenhum texto bruto de notificação é enviado para servidores externos ou compartilhado com terceiros. O app não utiliza `READ_SMS` nem `RECEIVE_SMS`."*
- **Dica:** grave um vídeo curto de 30–60s mostrando: (1) abrir *Mais → Notificações*, (2) tocar em *Ativar acesso*, (3) o modal **Aviso em Destaque (*Prominent Disclosure*)** aparecendo na tela e (4) o usuário confirmando o lançamento sugerido.

---

## 7. Enviar o `.aab` e Cumprir a Faixa de Testes

1. Em **Política do app → Conteúdo do app**, conclua: Política de Privacidade, Anúncios (**Não contém anúncios**), Classificação etária, Público-alvo (**18+ / Adultos**), Recursos financeiros (**Aplicativo de orçamento/finanças pessoais — não concede empréstimos nem realiza transações bancárias reais**) e Segurança dos dados.
2. Envie o arquivo `Julius.aab` primeiro para **Testes internos** e valide em aparelho real:
   - Login com Google (confirme SHA-1 do Play App Signing no Firebase);
   - Modal *Prominent Disclosure* antes da permissão de notificações;
   - Backup JSON/CSV, geração de PDF com Pix BR Code e modo biometria;
   - Fluxo de **Excluir conta e dados na nuvem** usando uma conta Google de teste.
3. Contas pessoais novas na Play Console exigem **Teste fechado** (mínimo de testadores e dias contínuos exigidos pelo Google na data do envio) antes de liberar a faixa de **Produção**. Contas PJ (Organização) não têm essa trava.
4. Lembre-se de incrementar `versionCode` (atualmente `10`) e `versionName` (atualmente `"1.5.0"`) em `app/build.gradle.kts` a cada novo envio.

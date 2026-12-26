# Política de Privacidade e Exclusão de Dados — Julius

**Última atualização:** 26 de dezembro de 2026  
**Aplicativo:** Julius — Controle Financeiro Pessoal (`com.willmedina.julius`)  
**Responsável / Controlador de Dados:** Will Medina  
**Contato de privacidade e suporte:** suporte@willmedina.com *(substitua pelo seu e-mail oficial antes de publicar)*

Esta Política de Privacidade descreve como o aplicativo **Julius** coleta, utiliza, armazena, protege e exclui informações dos usuários, em conformidade com a **Lei Geral de Proteção de Dados (LGPD — Lei nº 13.709/2018)** e com as **Políticas do Programa para Desenvolvedores da Google Play**.

---

## 1. Modos de Uso: Offline ou com Conta Google

Você pode utilizar o Julius de duas formas:

- **Modo 100% Offline:** todos os lançamentos financeiros, contas, cartões, categorias, orçamentos, cofrinhos, tags, regras e preferências ficam armazenados **exclusivamente no banco de dados local (SQLite/Room)** do seu aparelho. Nenhum dado é enviado para a nuvem.
- **Modo Sincronizado (opcional via Conta Google):** ao optar por entrar com Google, utilizamos **Firebase Authentication** e **Cloud Firestore** (Google Cloud) apenas para autenticar sua identidade e sincronizar seus registros financeiros em tempo real entre os seus dispositivos autorizados ou com um parceiro convidado por você via código de 6 caracteres.

---

## 2. Dados Coletados e Finalidade

| Tipo de dado | Onde é processado | Finalidade | Compartilhado com terceiros? |
|---|---|---|---|
| **Dados da conta Google** (UID, nome de exibição e e-mail) | Firebase Auth & Firestore (somente se você fizer login) | Autenticar seu acesso e identificar membros de um espaço financeiro compartilhado | **Não** (apenas infraestrutura Google/Firebase) |
| **Lançamentos e cadastros financeiros** (contas, cartões, categorias, valores, descrições, orçamentos, metas, faturas e notas) | SQLite local no aparelho; Firestore se o login Google estiver ativo | Fornecer o controle financeiro pessoal, relatórios, projeções e sincronização | **Não** |
| **Notificações de bancos e SMS financeiros** (`NotificationListenerService`, opcional) | **Exclusivamente no aparelho (on-device)** | Ler título e texto apenas das notificações dos aplicativos financeiros selecionados por você para identificar valor, data, estabelecimento e final do cartão e sugerir lançamentos na fila local | **Não** — o texto bruto das notificações **nunca** é enviado para servidores externos nem vendido/compartilhado |
| **Biometria / PIN do aparelho** | API nativa do Android (`BiometricPrompt`) | Bloquear a abertura do app localmente quando você ativa a opção | **Não** — o Julius nunca recebe ou armazena sua digital/rosto |
| **Arquivos exportados / importados** (CSV, JSON, OFX, PDF) | Localmente via seletor nativo do Android (SAF) | Backup manual, importação de extratos bancários e geração de PDF/Pix BR Code | **Não** (somente se você escolher compartilhar o arquivo) |

---

## 3. Permissões Sensíveis — Acesso a Notificações (`NotificationListenerService`)

A leitura automática de notificações bancárias e SMS é **100% opcional** e só é ativada após você aceitar explicitamente o **Aviso em Destaque (*Prominent Disclosure*)** dentro do aplicativo e habilitar a permissão nas configurações do Android.

- O Julius **não** solicita permissão `READ_SMS` nem `RECEIVE_SMS`.
- Apenas pacotes de aplicativos bancários/financeiros e apps de SMS habilitados por você na tela *Notificações* são analisados localmente.
- Mensagens que não parecem compras/Pix/transferências (como códigos OTP de verificação, propagandas ou conversas pessoais) são descartadas imediatamente em memória.
- O texto bruto das notificações **nunca** é transmitido para fora do dispositivo. Somente um lançamento confirmado manualmente por você entra na sincronização em nuvem (caso você esteja conectado com Google).
- Você pode desativar a permissão a qualquer momento em **Configurações do Android → Notificações → Acesso a notificações**.

---

## 4. Espaços Financeiros Compartilhados

Caso você gere um **código de convite de 6 caracteres** e o compartilhe com outra pessoa (ou insira um código recebido), ambos os membros autorizados poderão visualizar e editar os lançamentos daquele espaço financeiro. As regras de segurança *zero-trust* do Firestore impedem que qualquer outro usuário da internet acesse seus dados. Você pode sair de um espaço compartilhado ou regenerar o código de convite a qualquer momento na aba **Mais → Sincronizar**.

---

## 5. Exclusão de Conta e de Todos os Dados (LGPD e Google Play)

Você tem total controle para excluir sua conta e seus dados a qualquer momento:

### Pelo próprio aplicativo (exclusão imediata)
1. Abra o Julius e acesse **Mais → Sincronizar**.
2. Na seção **Zona de Privacidade da Conta**, toque em **Excluir conta e dados na nuvem**.
3. Escolha se deseja também apagar os dados salvos localmente neste aparelho e confirme a exclusão.

Ao confirmar, o aplicativo executará imediatamente:
- Cancelamento da sincronização em tempo real;
- Remoção do seu vínculo em eventuais espaços compartilhados de terceiros;
- Exclusão definitiva de todas as transações, cadastros, convites e metadados do seu espaço pessoal no Cloud Firestore;
- Exclusão definitiva do seu perfil (`/users/{uid}`) no Firestore;
- Exclusão da sua conta no Firebase Authentication;
- Limpeza opcional do banco local SQLite (contas, lançamentos, notificações pendentes e regras aprendidas).

### Solicitação por e-mail (caso tenha desinstalado o app)
Caso não tenha mais acesso ao aplicativo instalado, envie um e-mail para **suporte@willmedina.com** a partir do mesmo endereço Google utilizado no Julius, com o assunto **"Exclusão de Conta Julius"**. Os dados em nuvem associados serão removidos definitivamente em até **7 dias úteis**.

---

## 6. Segurança e Retenção

- Toda comunicação com o Firebase ocorre exclusivamente sob criptografia **TLS/HTTPS**.
- Os dados em nuvem permanecem armazenados apenas enquanto sua conta estiver ativa ou até que você solicite a exclusão.
- Os dados locais no modo offline permanecem sob seu controle no dispositivo até que você limpe os dados do app ou o desinstale.
- O Julius **não** exibe anúncios de terceiros, **não** realiza rastreamento comportamental publicitário e **não** vende dados pessoais.

---

## 7. Crianças e Adolescentes

O Julius é destinado ao público adulto para gestão financeira pessoal e não coleta intencionalmente dados de crianças menores de 13 anos.

---

## 8. Alterações nesta Política

Eventuais atualizações desta Política de Privacidade serão publicadas nesta mesma página, com a data de revisão atualizada no topo do documento.

---

## 9. Como Publicar Esta Página (Checklist Rápido)

Para atender ao requisito de URL pública do Google Play Console:
1. Publique o conteúdo acima como HTML ou página pública em **GitHub Pages**, **Cloudflare Pages** ou **Firebase Hosting**.
2. Caso o repositório de código continue **Privado**, use **Cloudflare Pages** ou **Firebase Hosting** (gratuitos) para expor apenas a página de Política de Privacidade em uma URL pública HTTPS.
3. Atualize `PRIVACY_POLICY_URL` em `app/src/main/java/com/willmedina/julius/util/AppLegalConfig.kt` e cadastre essa mesma URL no Google Play Console.

# Lista de tarefas Android

Aplicativo Android em Kotlin para criar, editar, concluir e reabrir tarefas, organizadas por data. As tarefas ficam salvas no próprio dispositivo.

## Abrir no Android Studio

1. Escolha **Open** e selecione esta pasta.
2. Confie no projeto caso o Android Studio solicite e aguarde a sincronização do Gradle. Instale o SDK 37.1 se for solicitado.
3. Selecione um emulador ou aparelho Android e pressione **Run**.

O projeto requer JDK 17 e Android SDK 37.1 e já inclui o Gradle Wrapper (`9.6.0`). O Android Studio pode usar o JDK integrado.

Os dados da versão anterior de terminal não são importados automaticamente.

## Gerar a versão assinada (release)

1. Crie a chave uma única vez, fora da pasta do projeto (PowerShell):

   ```powershell
   New-Item -ItemType Directory -Force D:\Dev\Chaves
   & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore D:\Dev\Chaves\listadetarefas.jks -alias listadetarefas -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Copie `keystore.properties.exemplo` para `keystore.properties` e preencha as senhas.
3. Gere o arquivo:

   ```powershell
   .\gradlew.bat app:assembleRelease   # APK, para instalar direto no aparelho
   .\gradlew.bat app:bundleRelease     # AAB, para enviar à Play Store
   ```

   Saídas em `app/build/outputs/apk/release/` e `app/build/outputs/bundle/release/`.

Guarde uma cópia da chave e das senhas em local seguro. Sem elas não é possível atualizar o app já instalado.

# Escape the Minecraft Backrooms

Minecraft 1.20.1 / Minecraft Forge 47 向けのModです。ワールドに入るとVHS風の画面効果（横方向の揺れ、色ずれ、走査線、粒状感、画面を流れるトラッキング帯）が有効になり、`V` キーで切り替えられます。現時点ではBackroomsの生成機能はまだありません。

## GitHub Actions で JAR を作る

`.github/workflows/build.yml` は、ブランチへの push、Pull Request、または Actions の **Build Forge mod → Run workflow** でビルドを実行します。成功した実行を開き、Artifacts から `escape-the-minecraft-backrooms-forge-1.20.1` をダウンロードしてください。中にある JAR を `mods` フォルダーへ入れます。

- Java: 17
- Minecraft: 1.20.1
- Forge: 47.2.0
- ビルド: `gradle --no-daemon build`

ローカルで Gradle と Java 17 が使える環境なら、同じコマンドで `build/libs/` に JAR を生成できます。

## GitHub Release に JAR を添付する

GitHub の **Releases → Draft a new release** からタグを選ぶか作成し、Release を公開してください。`Publish Forge mod JAR` ワークフローが Java 17 でビルドし、生成した JAR をその Release に添付します。タグが指すコミットにこのワークフローとModのコードが含まれている必要があります。

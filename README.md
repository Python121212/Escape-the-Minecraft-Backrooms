# Escape the Minecraft Backrooms

Minecraft 1.20.1 / Minecraft Forge 47 向けのModです。ワールドに入るとVHS風画面効果（疎な走査線、移動するトラッキング帯、色ずれしたテープノイズ）が有効になり、`V` キーで切り替えられます。走査線の位置は解像度変更時だけ計算し、ノイズは小さな2枚のテクスチャを使い回して4 tickごとに切り替えます。全画面シェーダーや毎フレームの乱数生成は使いません。現時点ではBackroomsの生成機能はまだありません。

## GitHub Actions で JAR を作る

`.github/workflows/build.yml` は、ブランチへの push、Pull Request、または Actions の **Build Forge mod → Run workflow** でビルドを実行します。成功した実行を開き、Artifacts から `escape-the-minecraft-backrooms-forge-1.20.1` をダウンロードしてください。中にある JAR を `mods` フォルダーへ入れます。

- Java: 17
- Minecraft: 1.20.1
- Forge: 47.2.0
- ビルド: `gradle --no-daemon build`

ローカルで Gradle と Java 17 が使える環境なら、同じコマンドで `build/libs/` に JAR を生成できます。

## GitHub Release に JAR を添付する

GitHub の **Releases → Draft a new release** からタグを選ぶか作成し、Release を公開してください。`Publish Forge mod JAR` ワークフローが Java 17 でビルドし、生成した JAR をその Release に添付します。タグが指すコミットにこのワークフローとModのコードが含まれている必要があります。

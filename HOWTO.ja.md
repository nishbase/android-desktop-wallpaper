# android-desktop-wallpaper の使い方

[English](HOWTO.md) | 日本語

[インストール](README.ja.md#インストールtermux)済みであることを前提に、スマートフォン本体のTermuxから操作します。

## 1. ADBに接続する

Androidの設定で開発者向けオプションとワイヤレスデバッグを有効にし、外部ディスプレイを接続します。

初回は「ペア設定コードによるデバイスのペア設定」を開きます。

```sh
adb pair IP:PAIRING_PORT
```

IPとポートを設定画面の値に置き換え、求められたらペア設定コードを入力します。次にワイヤレスデバッグのメイン画面に表示される接続用アドレスとポートを使います。ペア設定用ポートとは異なる場合があります。

```sh
adb connect IP:CONNECTION_PORT
adb devices
```

状態が `device` の認証済み端末が1台必要です。再起動やネットワーク変更後は現在のポートを確認して再接続します。アドレス、ペア設定コード、ADBの鍵は公開しないでください。作業終了後はワイヤレスデバッグを無効にしてください。

## 2. 壁紙画像を用意する

```sh
mkdir -p ~/Wallpapers
termux-setup-storage
```

権限を求められたら許可します。写真やAI生成画像を端末に保存してください。今回の検証環境ではChatGPTの画像はPicturesに保存されましたが、アプリやバージョンによってDownloadなどに保存される場合もあります。

最近保存した画像を探すには：

```sh
find ~/storage/shared/Pictures ~/storage/shared/Download ~/storage/shared/DCIM -type f -mmin -60 2>/dev/null
```

対象のファイル名を確認し、以下の例の名前を置き換えてコピーします。

```sh
cp ~/storage/shared/Pictures/phone.png ~/Wallpapers/phone.png
cp ~/storage/shared/Pictures/desktop.png ~/Wallpapers/desktop.png
```

JPEGとPNGは検証済みです。元画像は残しておいてください。画像は画面に合わせて中央基準で切り抜かれるため、画面と同じ縦横比の画像を使うと意図しない切り抜きを防げます。

## 3. 壁紙を適用する

```sh
desktop-wallpaper ~/Wallpapers/phone.png ~/Wallpapers/desktop.png --auto-phone-size --auto-desktop-size
```

第1引数はスマートフォン、第2引数はデスクトップ用です。`Wallpaper data submitted successfully.` が表示されたら両画面を目視で確認します。

自動検出できない場合は解像度を手動指定します（Pixel 11 ProとXREAL R1の例）。

```sh
desktop-wallpaper ~/Wallpapers/phone.png ~/Wallpapers/desktop.png --phone-size 1080x2410 --desktop-size 1920x1080
```

## 4. 活用例：屋外AR用のSFコクピット壁紙

中央をほぼ完全な黒にし、左右に暗い計器パネルを配置した横長の画像を用意します。画像生成AIへの指示例：

> 16:9の一人称視点のSFコクピット壁紙。横幅はおおむね5：6：5。中央は黒を基調とし、細い円形HUDとクロスヘアを浮かべる。左右は黒に近い計器画面にシアンやアンバーの控えめなUIを配置する。風景や広い発光面は入れない。

生成画像を保存し、`~/Wallpapers/cockpit.png` にコピーします。通常のデスクトップ壁紙は `~/Wallpapers/desktop.png` に残します。

```sh
desktop-wallpaper ~/Wallpapers/phone.png ~/Wallpapers/cockpit.png --auto-phone-size --auto-desktop-size
```

通常の壁紙に戻すには手順3を再実行します。どちらもスマートフォン用画像は共通です。光学透過型ディスプレイでは黒い部分の発光を抑えられますが、実際の視認性は機器や周囲の環境に依存します。HUDは装飾であり、実際の計測値ではありません。安全な視界を妨げる状況やナビゲーション用途には使用しないでください。

## 5. トラブルシューティング

- **Connect exactly one authorized ADB device**：`adb devices` で状態を確認し、現在のアドレスとポートで再接続します。不要なADB接続は切断してください。
- **Cannot read image**：ファイル名とストレージ権限を確認します。`ls -lt ~/storage/shared/Pictures/` や `ls -lt ~/storage/downloads/` で一覧を表示できます（末尾のスラッシュに注意）。
- **Invalid image**：元画像が正常に開けるか確認し、正常なJPEGまたはPNGで試してください。
- **外部画面を自動検出できない**：外部画面を接続するか、横向きの解像度を手動指定してください。
- **classes.dex not found**：リポジトリのディレクトリで `bash install.sh` を再実行してください。

検証環境では再起動・再接続後も壁紙が維持されました。ADBは壁紙変更時のみ必要です。

## 6. 更新・アンインストール

```sh
cd ~/android-desktop-wallpaper
git pull --ff-only
bash install.sh
```

```sh
cd ~/android-desktop-wallpaper
bash uninstall.sh
hash -r
```

アンインストールはCLIとDEXを削除します。元画像と設定済みの壁紙は削除しません。

[実機検証記録](docs/device-test.md)と[制約](README.ja.md#制約)も参照してください。他機種・他ディスプレイは未検証です。

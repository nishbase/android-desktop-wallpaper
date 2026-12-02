# android-desktop-wallpaper

[English](README.md) | 日本語

Androidのデスクトップモードで、スマートフォン本体とは別の壁紙を設定するツールです。root権限は不要です。

**試験的なα版です。** Android 17を搭載したPixel 11 ProとXREAL R1の組み合わせで、試作版の動作を確認しました。再起動・再接続後も壁紙は維持されました。Android 17ビルド `CP4A.261105.040.D1` で、Android標準の画像処理を用いるCLIをJPEG写真2枚で実機検証しました。壁紙の分離と再起動・再接続後の維持に成功したとの報告を得ています。

## 動作確認済み環境

| 項目 | 確認済みの構成 |
| --- | --- |
| スマートフォン | Google Pixel 11 Pro |
| OS | Android 17（`CP4A.261105.040.D1`） |
| 外部ディスプレイ | XREAL R1 |
| 切り抜き指定 | 縦1080 × 2410 / 横1920 × 1080 |
| リリース | v0.3.0-alpha |

この構成でJPEG画像による壁紙の分離、再起動・再接続後の維持を確認しました。他機種・他ディスプレイは未検証です。

## インストール（Termux）

```sh
pkg install git android-tools openjdk-25 d8
git clone https://github.com/nishbase/android-desktop-wallpaper.git
cd android-desktop-wallpaper
bash install.sh
```

開発者向けオプションとワイヤレスデバッグを有効にしてください。設定画面に表示されるアドレスとペアリングコードを使い、自分の端末にADBでペアリング・接続します。ペアリング用と接続用のポート番号は異なる場合があります。`adb devices` で認証済みの端末が1台表示されることを確認してください。ペアリングコードやADBの鍵は共有しないでください。

## 使い方

ADB接続、画像の保存、AR用コクピット壁紙、トラブル対処は[詳しい使い方](HOWTO.ja.md)を参照してください。

```sh
desktop-wallpaper /sdcard/Pictures/phone.png /sdcard/Pictures/desktop.png
```

第1引数にスマートフォン用、第2引数にデスクトップ用の画像を指定します。システム（ホーム画面）の壁紙が上書きされるため、元の画像は保存しておいてください。ADB接続が必要なのは壁紙を設定するときだけで、設定後の常時接続は不要です。

### 詳細オプション

```sh
desktop-wallpaper phone.jpg desktop.jpg --auto-phone-size --auto-desktop-size
desktop-wallpaper phone.jpg desktop.jpg --phone-size 1080x2410 --desktop-size 1920x1080
bash uninstall.sh
```

スマートフォンの自動検出には `adb shell wm size` の有効解像度を使用します。外部画面の自動検出はXREAL R1で確認済みです。解像度の手動指定も可能です。EXIF全8方向、9000 × 6000のJPEG、透過PNG、破損画像の拒否は実機検証に合格しました。CLIとDEXの削除および再インストールを確認しました。開発版でも再起動・再接続後の壁紙維持に成功したとの報告を得ています。[実機検証記録](docs/device-test.md)も参照してください。

## 仕組み

AndroidのBitmapFactory、Canvas、Bitmapで縦向きと横向きの画像を含むビットマップ（既定の解像度では3490 × 2410ピクセル）を合成します。ADB shellの `app_process` でJavaの補助プログラムを実行し、リフレクションを用いてAndroidの壁紙サービスを呼び出します。その際、画面の向きごとに異なる切り抜き範囲（crop hints）を指定します。ディスプレイIDごとに壁紙を設定するAPIではありません。

## 制約

- 解像度の自動検出は上記の構成でのみ検証済みです。

- 既定の画像サイズは縦向きは1080 × 2410、横向きの切り抜き指定に用いる解像度は1920 × 1080です。それ以外の構成は未検証です。
- Androidの非SDKインターフェースを使用しているため、端末やOSの更新によって仕様変更や利用制限の影響を受ける可能性があります。
- システムの壁紙が対象です。個別に設定されたロック画面の壁紙は対象外です。
- root権限や常駐サービスは不要です。サードパーティーのバイナリは同梱していません。
- ワイヤレスデバッグが不要になったら無効にしてください。

## 過去の問題：ImageMagickの起動障害（v0.1.0-alpha）

Androidビルド `CP4A.261105.040.D1` では、TermuxのImageMagick 7.1.2.25（libjxl 0.11.2-1）が起動できない現象を確認しています。

`libdng_sdk.so` が `JxlResizableParallelRunner` を解決できません。Androidはシンボルバージョン `LIBJXL_PLATFORM` を要求しますが、Termuxでは `libjxl_threads.so` が同関数を `JXL_0` として公開しています。依存ライブラリの一覧では、`libjxl.so` がTermux側のものに解決されています。

スレッド用ライブラリの事前読み込みや、ライブラリ検索パスに関する環境変数の解除では解消しませんでした。再起動時のOSアップデート（旧ビルド：`CD1A.260905.001.B1`）が発生契機と推測していますが、正確な契機は独立に検証できていません。現行実装ではImageMagickへの依存を廃止しています。

## ライセンス

Apache-2.0。詳細は [LICENSE](LICENSE) を参照してください。Android、Termux、OpenJDK、D8、ADBは外部依存関係であり、それぞれのライセンスが適用されます。AIの支援を受けて開発しています。

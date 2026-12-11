# 勤怠管理アプリ

個人向けのAndroid勤怠管理アプリです。ログインや外部サーバーは不要で、勤務記録はRoomを使って端末内に保存します。

## 主な機能

- 月間カレンダー、月間出勤日数・実働時間の集計
- 勤務日の登録・編集・削除、勤務履歴の確認
- 勤務時刻・休憩時間のHH:MM表記
- 日またぎ勤務と0分休憩を含む分単位の実働時間計算
- 月別CSVの保存（UTF-8 BOM付き、Android標準のファイル保存画面を使用）
- 標準休憩時間の設定（初期値60分）

## 構成

- `app/src/main/java/jp/co/kintai/data`: RoomのEntity・DAO・Database、勤務時間計算
- `app/src/main/java/jp/co/kintai/ui`: Compose画面とテーマ
- `app/src/test`: 勤務時間計算のユニットテスト

## ビルド

JDK 17、Android SDK（API 35）を用意し、リポジトリのルートで実行します。

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

APKは `app/build/outputs/apk/debug/app-debug.apk` に生成されます。

# デプロイ

⚠️ **ネットワークに関する注意**: ブリッジはドローン (`192.168.1.1`) に到達できる
必要があります。クラウド上の VPS では到達できません。VPS へのデプロイは
**ページのホスティング / UI の確認** のために行い、**飛行させる** には、ドローンの
Wi-Fi に接続されたマシン (Raspberry Pi、ノート PC) 上でまったく同じリポジトリを
起動します。コマンドは同一で、動かす場所だけが変わります。

---

## オプション 0 — Okko と同様に自分の VPS 上で (Caddy 1G-Radar + sslip.io)

Okko と同じ仕組みです。1G-Radar の Caddy が `edge` ネットワーク上で HTTPS によって
UI を配信します。1G-Radar にも Okko にも手を加えません。

```bash
scp -r dobby-web/ ユーザー名@51.38.243.181:~/
ssh ユーザー名@51.38.243.181
cd ~/dobby-web
sudo bash deploy/install.sh
```

得られるアドレス: **https://dobby.51-38-243-181.sslip.io** (初回アクセス時に証明書発行)。
更新: `git pull && sudo bash deploy/install.sh`

⚠️ VPS 上では UI は表示されますが、ドローンは **操縦できません**
(192.168.1.1 への経路がないため)。これは UI のショーケースです。操縦は、ドローンの
Wi-Fi 上で起動した同じリポジトリで行います (以下のオプション、`--network host`)。

---

## オプション 1 — Docker (推奨、ffmpeg まで全部入り)

ローカルマシンでフォルダを VPS に送ります:

```bash
scp -r dobby-web/ ユーザー名@VPSのIP:~/
```

次に VPS 上で:

```bash
cd ~/dobby-web
docker build -t dobby .
docker run -d --name dobby --restart unless-stopped --network host dobby
```

- `--network host` は **必須** です: ブリッジは UDP (ポート 8000 / 7078) を使い、
  ホストのネットワークスタックを共有する必要があります。
- ページには `http://VPSのIP:8080` でアクセスできます。

ログ / 停止:
```bash
docker logs -f dobby
docker stop dobby && docker rm dobby
```

---

## オプション 2 — Docker なし (Python + systemd)

VPS 上で:

```bash
sudo apt update && sudo apt install -y python3-pip ffmpeg
sudo useradd -r -s /usr/sbin/nologin dobby 2>/dev/null || true
sudo mkdir -p /opt/dobby-web
sudo cp -r ~/dobby-web/* /opt/dobby-web/
sudo pip install -r /opt/dobby-web/requirements.txt

sudo cp /opt/dobby-web/dobby-bridge.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now dobby-bridge
```

状態 / ログ:
```bash
systemctl status dobby-bridge
journalctl -u dobby-bridge -f
```

---

## オプション 3 — サービス化せずすぐ起動 (テスト)

```bash
cd ~/dobby-web
pip install -r requirements.txt
sudo apt install -y ffmpeg
python3 bridge.py
```

その後 `http://VPSのIP:8080` を開きます。

---

## Git 経由 (`git pull` を使いたい場合)

このフォルダはすでに Git リポジトリです。自分のマシンから GitHub/GitLab に push します:

```bash
cd dobby-web
git remote add origin git@github.com:自分のアカウント/dobby-web.git
git push -u origin main
```

次に VPS (または飛行させる Raspberry Pi) 上で:

```bash
git clone https://github.com/自分のアカウント/dobby-web.git
cd dobby-web
pip install -r requirements.txt && sudo apt install -y ffmpeg
python3 bridge.py
```

---

## VPS のファイアウォール

ポート **8080/tcp** (ページ + WebSocket + 映像) を開けます:

```bash
sudo ufw allow 8080/tcp
```

UDP ポート 7088/8000/7078 はドローンとのローカル接続にのみ使われます。
インターネット側で開ける必要はありません。

"""
Creates an HTML page with a big QR code for Expo Go, so the phone can connect even when the
terminal does not show Expo's QR code.

    python tools/make_qr_page.py exp://192.168.1.10:8081 <output.html>
"""
import base64
import io
import sys

import qrcode

url, out = sys.argv[1], sys.argv[2]
img = qrcode.make(url, box_size=12, border=2)
buf = io.BytesIO()
img.save(buf, format="PNG")
png = base64.b64encode(buf.getvalue()).decode()

html = f"""<!doctype html><html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1"><title>PlantCare - scan with Expo Go</title>
<style>
 body {{ margin:0; font-family: Segoe UI, Arial, sans-serif; background:#FAF6EE; color:#1F2D24; }}
 .wrap {{ max-width:760px; margin:0 auto; padding:28px 20px; text-align:center; }}
 h1 {{ color:#1B4332; margin:0 0 4px; font-size:30px; }}
 .qr {{ background:#fff; display:inline-block; padding:18px; border-radius:22px; box-shadow:0 6px 24px rgba(27,67,50,.12); margin:18px 0; }}
 .qr img {{ width:320px; height:320px; image-rendering:pixelated; }}
 .url {{ font-family:Consolas, monospace; font-size:26px; font-weight:700; background:#D8F3DC; color:#1B4332; padding:12px 18px; border-radius:14px; display:inline-block; }}
 ol {{ text-align:left; display:inline-block; font-size:17px; line-height:1.7; margin-top:20px; }}
 .ur {{ direction:rtl; font-size:19px; line-height:2; margin-top:18px; background:#fff; border-radius:16px; padding:14px 20px; text-align:right; }}
 .note {{ color:#5F7266; font-size:14px; margin-top:16px; }}
</style></head><body><div class="wrap">
<h1>🌿 PlantCare - open on your phone</h1>
<div>Keep the black "PlantCare Mobile" window open while you use the app.</div>
<div class="qr"><img alt="QR code for {url}" src="data:image/png;base64,{png}"></div>
<div><div class="url">{url}</div></div>
<ol>
 <li>Phone and PC on the <b>same Wi-Fi</b> (mobile data off).</li>
 <li>Open <b>Expo Go</b> on the phone → tap <b>Scan QR code</b> → scan the code above.</li>
 <li>No scanner? In Expo Go tap <b>Enter URL manually</b> and type the address shown above exactly.</li>
 <li>First load takes 1-2 minutes. Then the green PlantCare screen opens.</li>
</ol>
<div class="ur">
 ۱۔ فون اور کمپیوٹر ایک ہی وائی فائی پر ہوں (موبائل ڈیٹا بند کریں)۔<br>
 ۲۔ فون میں <b>Expo Go</b> کھولیں ← <b>Scan QR code</b> دبائیں ← اوپر والا کوڈ اسکین کریں۔<br>
 ۳۔ اسکینر نہ ہو تو Expo Go میں <b>Enter URL manually</b> دبا کر اوپر والا ایڈریس لکھیں۔<br>
 ۴۔ پہلی بار کھلنے میں ۱ سے ۲ منٹ لگ سکتے ہیں۔
</div>
<div class="note">If the phone cannot connect: run PlantCare-Mobile\\allow-phone-access.ps1 once as Administrator (Windows Firewall).</div>
</div></body></html>"""
with open(out, "w", encoding="utf-8") as f:
    f.write(html)
print(out)

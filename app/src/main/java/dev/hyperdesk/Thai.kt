package dev.hyperdesk

/** Exact-match Thai text for the interface; anything not listed stays in English. */
object Thai {
    private val map = """
System=ระบบ
Personalise=ปรับแต่ง
Display=หน้าจอ
Behaviour=การทำงาน
Shortcuts=คีย์ลัด
Status=สถานะ
Wallpaper=วอลเปเปอร์
Look=รูปลักษณ์
Mouse=เมาส์
Keyboard shortcuts=คีย์ลัดแป้นพิมพ์
Phone as touchpad=ใช้เครื่องเป็นทัชแพด
Local account=บัญชีในเครื่อง
Find a setting=ค้นหาการตั้งค่า
Search results=ผลการค้นหา
On=เปิด
Off=ปิด
Accent colour=สีเน้น
Desktop icon size=ขนาดไอคอนบนเดสก์ท็อป
Interface size on the monitor=ขนาดหน้าจอแสดงผล
Liquid glass (restart the desktop to apply)=กระจกใส (เปิดเดสก์ท็อปใหม่เพื่อใช้)
Taskbar size (restart the desktop to apply)=ขนาดแถบงาน (เปิดเดสก์ท็อปใหม่เพื่อใช้)
Clear=ใส
Frosted=ฝ้า
Small=เล็ก
Medium=กลาง
Large=ใหญ่
Transparent taskbar=แถบงานโปร่งใส
White theme=ธีมสีขาว
Taskbar on the left=แถบงานชิดซ้าย
Clock on wallpaper=นาฬิกาบนวอลเปเปอร์
Performance HUD=แสดงประสิทธิภาพเครื่อง
Choose video wallpaper (MP4)=เลือกวิดีโอวอลเปเปอร์ (MP4)
Your photo=รูปของคุณ
Do not disturb while docked=ห้ามรบกวนเมื่อต่อจอ
Show notifications on the monitor=แสดงการแจ้งเตือนบนจอ
Keep the mouse on the monitor=ให้เมาส์อยู่บนจอนอก
Turn the phone screen off when docked=ปิดจอเครื่องเมื่อต่อจอ
Setup guide=คู่มือตั้งค่า
Start=เริ่ม
Settings=การตั้งค่า
Apps=แอป
All apps=แอปทั้งหมด
All apps ›=แอปทั้งหมด ›
‹ Back=‹ กลับ
Results=ผลการค้นหา
Search=ค้นหา
Right-click: add to desktop=คลิกขวา: เพิ่มลงเดสก์ท็อป
Right-click: pin to taskbar=คลิกขวา: ปักหมุดที่แถบงาน
Bluetooth=บลูทูธ
""".trim().lines().associate { it.substringBefore('=') to it.substringAfter('=') }

    fun tr(s: String): String = if (C.thai) map[s] ?: s else s
}

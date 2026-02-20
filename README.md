# 🏦 Functional Distributed Banking System
### (ระบบธนาคารแบบกระจายศูนย์ในรูปแบบ Functional Programming)

โปรเจคนี้คือระบบจำลองธนาคารแบบกระจายศูนย์ (Distributed System) ที่พัฒนาด้วยภาษา Java โดยเน้นการประยุกต์ใช้หลักการ **Functional Programming (FP)** ในการจัดการ Logic และความต้องการด้าน Network เพื่อให้ Code มีความกระชับ อ่านง่าย และลดเงื่อนไขที่ซับซ้อน (Imperative code)

---

## 🚀 แนวคิดหลักของโปรเจค (Key Concepts)

### 1. Functional Programming on Network
เรานำแนวคิด FP มาใช้ในการจัดการกับความไม่แน่นอนของ Network และ Data Processing:
- **Monadic Error Handling**: ใช้คลาส `Try` เพื่อจัดการกับ Exception (เช่น Network Failure, Insufficient Funds) แทนการใช้ `try-catch` แบบเดิม ทำให้กระบวนการทำงานต่อกันเป็น Pipeline ได้อย่างลื่นไหล
- **Declarative Pipelines**: ใช้ Java `Stream` API ในการค้นหาบัญชี (Account Filtering) และการประมวลผลธุรกรรม (Transaction Processing) โดยไม่ใช้ `for-loop`
- **Null Safety**: ใช้ `Optional` เพื่อลดโอกาสเกิด `NullPointerException` ในการดึงข้อมูลบัญชีหรือเซสชันที่อาจไม่มีอยู่จริง

### 2. Distributed Computing (RMI)
ระบบใช้ **Java Remote Method Invocation (RMI)** เพื่อทำให้ Client (ATM) สามารถเรียกใช้คำสั่งจาก Server (Bank) ได้เหมือนกับการเรียกใช้ Method ภายในเครื่องเดียวกัน โดยมีการออกแบบ Interface ที่ชัดเจนในแพ็กเกจ `interfaces`

---

## 📂 โครงสร้างภายในโปรเจค (Project Structure)

- **`src/functional/`**: หัวใจของ FP ในโปรเจคนี้ บรรจุคลาส `Try.java` ที่ช่วยในการห่อหุ้ม Side-effects และการจัดการ Error ให้มาอยู่ในรูปแบบ Functional
- **`src/interfaces/`**: นิยาม Remote Interface (`BankInterface`, `StatementInterface`) ซึ่งเป็นข้อตกลง (Contract) ระหว่าง Client และ Server
- **`src/server/`**: ตรรกะฝั่งธนาคาร จัดการบัญชี, เซสชัน (Session Management), และการจัดเก็บข้อมูลในไฟล์ (`data.txt`) ในรูปแบบ Functional
- **`src/client/`**: ฝั่งผู้ใช้ (ATM & ATMGUI) ที่เชื่อมต่อกับธนาคารผ่าน Network เพื่อทำธุรกรรม

---

## 🛠 ฟีเจอร์ที่สำคัญ (Key Features)

- **Login & Session Management**: การตรวจสอบสิทธิ์และจัดการ Timeout ของ Session โดยใช้แนวคิด Functional Filtering
- **Banking Operations**: 
  - `Deposit` (ฝากเงิน)
  - `Withdraw` (ถอนเงิน)
  - `Inquiry` (สอบถามยอด)
  - `Statement` (ดูรายการเดินบัญชีย้อนหลัง)
- **Automatic Persistence**: บันทึกข้อมูลสถานะบัญชีลงในไฟล์โดยอัตโนมัติผ่าน Functional Wrapper

---

## 📖 ตัวอย่างโค้ดสไตล์ Functional

ตัวอย่างการค้นหา Session และตรวจสอบสถานะโดยไม่ใช้ `if-else`:

```java
private boolean checkSessionActive(long sessID) throws InvalidSessionException {
    return sessions.stream()
            .filter(s -> s.getClientId() == sessID)
            .findFirst()
            .map(s -> Optional.of(s)
                .filter(Session::isAlive)
                .map(alive -> true)
                .orElseThrow(() -> new RuntimeException("Session Timed Out")))
            .orElseThrow(InvalidSessionException::new);
}
```

---

## ⚙️ วิธีการรันโปรเจค (How to Run)

1. **Start Server**: 
   - รันคลาส `server.Bank` (สามารถระบุ Port เป็น Argument ได้ เช่น `7777`)
   - ตัวอย่าง: `java server.Bank 7777`

2. **Start Client**: 
   - **GUI Mode**: รันคลาส `client.ATMGUI` เพื่อใช้งานผ่านหน้าต่างโปรแกรม
   - **CLI Mode**: รันคลาส `client.ATM` พร้อมระบุ Arguments
   - ตัวอย่างคำสั่ง CLI:
     - Login: `java client.ATM localhost 7777 login user1 pass1`
     - Deposit: `java client.ATM localhost 7777 deposit <accNum> <amount> <sessionID>`
     - Withdraw: `java client.ATM localhost 7777 withdraw <accNum> <amount> <sessionID>`
     - Inquiry: `java client.ATM localhost 7777 inquiry <accNum> <sessionID>`

---

**พัฒนาโดย**: ทีมพัฒนา Functional Distributed Banking
**วัตถุประสงค์**: เพื่อการเรียนรู้การเขียนโปรแกรมเชิงฟังก์ชันบนระบบเครือข่าย

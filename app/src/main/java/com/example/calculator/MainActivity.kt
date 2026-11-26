package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // ✅ ส่วนตัวแปรหลักที่ใช้ในโปรแกรม
    private lateinit var display: TextView          // แสดงผลตัวเลข/ผลลัพธ์
    private var current = ""                        // ค่าที่กำลังพิมพ์อยู่
    private var operator = ""                       // เครื่องหมายที่เลือก (+, -, *, /)
    private var firstNumber = 0.0                   // ตัวเลขตัวแรก
    private var secondNumber = 0.0                  // ตัวเลขตัวที่สอง
    private var result = 0.0                        // เก็บผลลัพธ์การคำนวณ
    private var isNewOperation = true               // ใช้รีเซ็ตหน้าจอเมื่อเริ่มการคำนวณใหม่

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ✅ เชื่อม TextView กับ layout
        display = findViewById(R.id.txtDisplay)

        // ✅ กลุ่มปุ่มตัวเลข 0–9
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        // กำหนด event ให้ปุ่มตัวเลขทุกปุ่ม
        for (id in numberButtons) {
            findViewById<Button>(id).setOnClickListener {
                numberClicked((it as Button).text.toString())
            }
        }

        // ✅ ปุ่มเครื่องหมายพื้นฐาน
        findViewById<Button>(R.id.btnPlus).setOnClickListener { operatorClicked("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { operatorClicked("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { operatorClicked("*") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { operatorClicked("/") }

        // ✅ ปุ่มพิเศษ เช่น =, ล้าง, จุดทศนิยม, เปลี่ยนเครื่องหมาย
        findViewById<Button>(R.id.btnEquals).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { clearAll() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { addDot() }
        findViewById<Button>(R.id.btnSign).setOnClickListener { toggleSign() }
    }

    // ✅ เมื่อกดปุ่มตัวเลข
    private fun numberClicked(value: String) {
        if (isNewOperation) {
            display.text = ""            // ถ้าเป็นการเริ่มใหม่ ให้ล้างจอ
            isNewOperation = false
        }
        current += value                 // เพิ่มค่าตัวเลขที่กดต่อท้าย
        display.text = current           // แสดงค่าบนหน้าจอ
    }

    // ✅ เมื่อกดปุ่มเครื่องหมาย เช่น + - * /
    private fun operatorClicked(op: String) {
        if (current.isNotEmpty()) {      // ต้องมีตัวเลขก่อนถึงจะเลือกเครื่องหมายได้
            firstNumber = current.toDouble()
            operator = op
            current = ""                 // เคลียร์เพื่อรอรับตัวเลขตัวถัดไป
        }
    }

    // ✅ เมื่อกดปุ่ม =
    private fun calculateResult() {
        if (current.isNotEmpty()) {
            secondNumber = current.toDouble()
            result = when (operator) {
                "+" -> firstNumber + secondNumber
                "-" -> firstNumber - secondNumber
                "*" -> firstNumber * secondNumber
                "/" -> if (secondNumber != 0.0) firstNumber / secondNumber else Double.NaN
                else -> 0.0
            }
            // ถ้าหารด้วยศูนย์ → แสดง Error
            display.text = if (result.isNaN()) "Error" else result.toString()
            current = result.toString()
            isNewOperation = true        // เริ่มการคำนวณใหม่ได้
        }
    }

    // ✅ ปุ่มล้างค่าทั้งหมด (AC)
    private fun clearAll() {
        current = ""
        operator = ""
        firstNumber = 0.0
        secondNumber = 0.0
        result = 0.0
        display.text = "0"
        isNewOperation = true
    }

    // ✅ ปุ่มเพิ่มจุดทศนิยม
    private fun addDot() {
        if (!current.contains(".")) {
            if (current.isEmpty()) current = "0"  // ถ้ายังไม่มีเลข ให้ขึ้นต้นด้วย 0.
            current += "."
            display.text = current
        }
    }

    // ✅ ปุ่มเปลี่ยนเครื่องหมาย (+/-)
    private fun toggleSign() {
        if (current.isNotEmpty() && current != "0") {
            current = if (current.startsWith("-")) {
                current.substring(1)             // ถ้ามีเครื่องหมายลบ → เอาออก
            } else {
                "-$current"                      // ถ้าไม่มี → ใส่เครื่องหมายลบ
            }
            display.text = current
        }
    }
    
    private fun backspace() {
    // ถ้าจอกำลังแสดงผลลัพธ์อยู่ (เพิ่งกด =) ไม่ให้ลบ ป้องกันลบผลลัพธ์ทีละตัว
    if (isNewOperation) return

    if (current.isNotEmpty()) {
        current = current.dropLast(1)          // ตัดตัวสุดท้ายออก 1 ตัว

        // ถ้าลบจนเหลือแค่ "-" หรือว่าง ให้กลับเป็นว่าง
        if (current == "-" || current.isEmpty()) {
            current = ""
            display.text = "0"
        } else {
            display.text = current
        }
    }
}
}

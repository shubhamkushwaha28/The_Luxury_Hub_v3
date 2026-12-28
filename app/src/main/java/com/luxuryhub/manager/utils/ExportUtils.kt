package com.luxuryhub.manager.utils

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.luxuryhub.manager.R
import com.luxuryhub.manager.ShopConfig
import com.luxuryhub.manager.data.Article
import com.luxuryhub.manager.data.Sale
import java.io.File
import java.io.FileOutputStream

object ExportUtils {

    fun generateBillPdf(
        context: Context,
        shopName: String,
        shopType: String,
        shopAddress: String,
        shopPhone: String,
        sale: Sale
    ): File {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(420, 640, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Navy Header Banner
        paint.color = Color.parseColor("#1B2A59")
        canvas.drawRect(0f, 0f, 420f, 118f, paint)

        // Draw Shop Logo
        try {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.shop_logo)
            if (rawLogo != null) {
                val dest = Rect(20, 18, 96, 94)
                canvas.drawBitmap(rawLogo, null, dest, paint)
            }
        } catch (_: Exception) { }

        // Header Text
        paint.color = Color.parseColor("#E6C57A")
        paint.textSize = 19f
        paint.isFakeBoldText = true
        canvas.drawText(shopName, 112f, 46f, paint)

        paint.color = Color.WHITE
        paint.textSize = 11f
        paint.isFakeBoldText = false
        canvas.drawText(shopType, 112f, 66f, paint)
        canvas.drawText(shopAddress, 112f, 83f, paint)
        canvas.drawText("Phone: $shopPhone", 112f, 100f, paint)

        // Invoice & Bill Number
        paint.color = Color.BLACK
        paint.textSize = 12f
        paint.isFakeBoldText = true
        canvas.drawText("INVOICE / BILL", 24f, 146f, paint)
        paint.textSize = 11f
        canvas.drawText("Bill #: ${sale.billNumber}", 24f, 166f, paint)
        paint.isFakeBoldText = false
        canvas.drawText("Date: ${sale.saleDate}", 280f, 146f, paint)

        paint.color = Color.parseColor("#D4AF37")
        canvas.drawLine(24f, 178f, 396f, 178f, paint)

        paint.color = Color.BLACK
        canvas.drawText("Customer: ${sale.customerName.ifBlank { "Walk-in Customer" }}", 24f, 202f, paint)
        canvas.drawText("Mobile: ${sale.customerNumber}", 24f, 220f, paint)
        canvas.drawText("Address: ${sale.customerAddress}", 24f, 238f, paint)
        canvas.drawText("Payment Mode: ${sale.paymentMode}", 24f, 256f, paint)

        paint.color = Color.parseColor("#E5E0D5")
        canvas.drawLine(24f, 272f, 396f, 272f, paint)

        val finalTotal = (sale.sellingAmount - sale.discountAmount).coerceAtLeast(0.0)
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        canvas.drawText("Article Details", 24f, 298f, paint)
        paint.isFakeBoldText = false
        canvas.drawText("Article #: ${sale.articleNumber}", 24f, 322f, paint)
        canvas.drawText("Item: ${sale.articleName}", 24f, 342f, paint)
        canvas.drawText("Quantity: ${sale.quantitySold}", 24f, 362f, paint)
        canvas.drawText("Selling Amount: ${ShopConfig.CURRENCY}${"%.2f".format(sale.sellingAmount)}", 24f, 382f, paint)
        canvas.drawText("Discount (${"%.1f".format(sale.discountPercent)}%): -${ShopConfig.CURRENCY}${"%.2f".format(sale.discountAmount)}", 24f, 402f, paint)

        // Total box
        paint.color = Color.parseColor("#F5EFE2")
        canvas.drawRect(24f, 424f, 396f, 464f, paint)
        paint.color = Color.parseColor("#1B2A59")
        paint.isFakeBoldText = true
        paint.textSize = 15f
        canvas.drawText("Total Payable: ${ShopConfig.CURRENCY}${"%.2f".format(finalTotal)}", 36f, 450f, paint)

        // Footer greeting
        paint.color = Color.DKGRAY
        paint.isFakeBoldText = false
        paint.textSize = 11f
        canvas.drawText("Thank you for shopping at $shopName!", 24f, 510f, paint)
        canvas.drawText("We look forward to welcoming you again.", 24f, 528f, paint)

        pdf.finishPage(page)
        val file = File(context.cacheDir, "Bill_${sale.billNumber.ifBlank { sale.articleNumber }}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun openPdfPreview(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Bill PDF saved: ${file.name}", Toast.LENGTH_LONG).show()
        }
    }

    fun shareBillOnWhatsApp(context: Context, file: File, shopName: String, sale: Sale) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val finalTotal = "%.2f".format((sale.sellingAmount - sale.discountAmount).coerceAtLeast(0.0))
        val greetingName = sale.customerName.ifBlank { "Valued Customer" }
        val greetingMessage = buildString {
            appendLine("Namaste $greetingName,")
            appendLine()
            appendLine("Thank you for shopping with *$shopName*!")
            appendLine("Please find your purchase bill attached as a PDF.")
            appendLine()
            appendLine("Bill #: ${sale.billNumber}")
            appendLine("Item: ${sale.articleName} (${sale.articleNumber}) x ${sale.quantitySold}")
            appendLine("Discount: ${"%.1f".format(sale.discountPercent)}% (-${ShopConfig.CURRENCY}${"%.2f".format(sale.discountAmount)})")
            appendLine("Total Payable: ${ShopConfig.CURRENCY}$finalTotal")
            appendLine("Payment Mode: ${sale.paymentMode}")
            appendLine()
            append("Warm regards, $shopName")
        }

        val cleanPhone = sale.customerNumber.replace(Regex("[^0-9]"), "")
        val normalizedPhone = when {
            cleanPhone.length == 10 -> "91$cleanPhone"
            cleanPhone.length > 10 -> cleanPhone
            else -> ""
        }

        val targetPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
        var launched = false

        for (pkg in targetPackages) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, greetingMessage)
                if (normalizedPhone.isNotEmpty()) {
                    putExtra("jid", "$normalizedPhone@s.whatsapp.net")
                }
                setPackage(pkg)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(intent)
                launched = true
                break
            } catch (_: Exception) { }
        }

        if (!launched) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, greetingMessage)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(fallback, "Share Bill PDF"))
        }
    }

    fun exportCsv(context: Context, shopName: String, articles: List<Article>, sales: List<Sale>) {
        val file = File(context.cacheDir, "${shopName.replace(" ", "_")}_Stock_Report.csv")
        file.printWriter().use { out ->
            out.println("Type,Bill Number,Article Number,Article Name,Category,Purity/Weight,Amount/Price,Discount %,Discount Amt,Qty,Profit/Loss,Payment Mode,Party,Phone,Date")
            articles.forEach {
                out.println("STOCK,,${it.articleNumber},${it.articleName},${it.category},${it.purityOrWeight},${it.purchasedAmount},0,0,${it.quantity},0,,${it.purchasedFrom},,${it.purchasedDate}")
            }
            sales.forEach {
                out.println("SALE,${it.billNumber},${it.articleNumber},${it.articleName},,,${it.sellingAmount},${it.discountPercent},${it.discountAmount},${it.quantitySold},${it.profitOrLoss},${it.paymentMode},${it.customerName},${it.customerNumber},${it.saleDate}")
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Excel/CSV Report"))
    }
}

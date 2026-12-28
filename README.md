# The Luxury Hub — Jewellery & Cosmetics (Android v3)

## What's New in v3
1. **Auto-Incrementing Bill Number (`yyMMddNNN`)** — Automatically generates daily sequential bill numbers starting with the 2-digit year, month, and day (e.g., `261229001`, `261229002`), printed on both the PDF bill and WhatsApp message.
2. **Direct WhatsApp Text + PDF Share** — Uses the customer mobile number from the bill with the normalized `91` prefix to target WhatsApp / WhatsApp Business directly (with `<queries>` added in `AndroidManifest.xml`), sending the greeting summary text alongside the attached PDF bill.
3. **Automatic Stock Decrement & Live Article Auto-Suggest** — Selling an item automatically reduces its stock quantity. Typing a partial article number (e.g., `5522`) shows clickable suggestions from stock (`55220`, `55221`) with live available quantities.
4. **Percentage Discount (`%`)** — Enter discount as a percentage; the app automatically calculates the rupee discount amount, net payable total, and profit/loss.

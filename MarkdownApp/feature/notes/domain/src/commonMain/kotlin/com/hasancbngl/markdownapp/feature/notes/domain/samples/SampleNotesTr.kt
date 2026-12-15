package com.hasancbngl.markdownapp.feature.notes.domain.samples

import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** [SAMPLE_NOTES] in Turkish: same notes, order, pins and edit times; the Markdown syntax is unchanged. */
internal val SAMPLE_NOTES_TR = listOf(
    SampleNote(
        title = "Marky'ye hoş geldiniz",
        isPinned = true,
        editedAgo = 2.minutes,
        content = """
            **Markdown** ile yazın, *biçimlendirilmiş* olarak okuyun. Bu notu okunması gerektiği gibi görmek için **Önizleme**'ye geçin.

            ## Deneyin
            - [x] Bu notu açın
            - [ ] Önizlemede buradaki bir kutuyu işaretleyin
            - [ ] İlk notunuzu oluşturun

            ## Biçimlendirme
            Başlıklar için `#`, **kalın** için `**` ve *italik* için `*` kullanın.

            1. Listeler `-` veya `1.` ile başlar
            2. İki boşlukla iç içe yazın
               - bunun gibi

            ### Bilmekte fayda var
            > Biçimlendirme menülerde değil, metnin içinde.

            ```kotlin
            fun greet() = "Merhaba, Marky"
            ```

            Daha fazlası için [commonmark.org](https://commonmark.org).
        """.trimIndent(),
    ),
    SampleNote(
        title = "Yapılacaklar",
        isPinned = true,
        editedAgo = 1.hours,
        content = """
            - [ ] Ev sahibini ara
            - [ ] Pasaportu yenile
            - [x] Kahve filtresi al
            - [ ] Dişçiden randevu al
        """.trimIndent(),
    ),
    SampleNote(
        title = "Lizbon gezisi",
        isPinned = false,
        editedAgo = 3.hours,
        content = """
            ## Bavul
            - [x] Pasaport
            - [x] Şarj aleti
            - [ ] Güneş kremi

            ## İlk gün
            1. Alfama yürüyüşü
            2. 28 numaralı tramvayla Graça'ya
            3. Manteigaria'da pastéis de nata

            > Saudade: sevdiğiniz ve artık olmayan bir şeye duyulan özlem.
        """.trimIndent(),
    ),
    SampleNote(
        title = "Markdown kopya kâğıdı",
        isPinned = false,
        editedAgo = 5.hours,
        content = """
            # Başlık 1
            ## Başlık 2
            ### Başlık 3

            **kalın**, *italik*, `satır içi kod`, [bir bağlantı](https://example.com)

            - madde
            1. numaralı
            - [ ] kontrol listesi

            > alıntı

            ```
            kod bloğu
            ```
        """.trimIndent(),
    ),
    SampleNote(
        title = "Okuma notları: Deep Work",
        isPinned = false,
        editedAgo = 26.hours,
        content = """
            **Dikkat kalıntısı**: bir işten diğerine geçtiğinizde dikkatinizin bir kısmı önceki işte takılı kalır.

            - Derin çalışmayı 90 dakikalık bloklara planlayın
            - Yüzeysel işleri (e-posta, sohbet) sabit zaman dilimlerinde toplayın
            - Günün sonunda bir kapanış ritüeli yapın

            > Neyin önemli olduğunu netleştirmek, neyin önemli olmadığını da netleştirir.
        """.trimIndent(),
    ),
    SampleNote(
        title = "Proje fikirleri",
        isPinned = false,
        editedAgo = 3.days + 2.hours,
        content = """
            Sizi uyarmadan önce hava tahminine bakan bir bitki sulama hatırlatıcısı.

            ## Diğer fikirler
            - Birimleri dönüştüren tarif ölçekleyici
            - Geziler için bavul listesi oluşturucu
        """.trimIndent(),
    ),
    SampleNote(
        title = "Şakşuka",
        isPinned = false,
        editedAgo = 9.days,
        content = """
            ## Malzemeler
            - 1 soğan, 2 biber, 3 diş sarımsak
            - 1 çay kaşığı kimyon, 1 çay kaşığı tatlı toz biber
            - 1 kutu domates
            - 6 yumurta, beyaz peynir

            ## Yapılışı
            1. Soğan ve biberleri yumuşatın
            2. Baharatları ve domatesleri ekleyip 10 dakika pişirin
            3. Yumurtaları kırın, beyazları tutana kadar kapağı kapalı pişirin
        """.trimIndent(),
    ),
    SampleNote(
        title = "Hediye fikirleri",
        isPinned = false,
        editedAgo = 13.days,
        content = """
            - Annem: seramik kursu
            - Alex: o yeniden basılan plak
            - Sam: iyi bir şef bıçağı
        """.trimIndent(),
    ),
)

# PRODUCT REQUIREMENTS DOCUMENT (PRD) & SYSTEM PROMPT
**Instruksi untuk AI Studio:** Bertindaklah sebagai Senior Full-Stack & Mobile Web Developer (React, Tailwind CSS, Web Speech API, Gemini API). Bangun sebuah aplikasi web progresif (*Mobile-First Progressive Web App*) yang siap dibungkus menjadi **Aplikasi Android (.APK / TWA)** berdasarkan spesifikasi lengkap berikut ini.

---

## 1. Identitas Aplikasi
* **Nama Aplikasi:** SpeakUp SMA: Aplikasi Interaktif Latihan Speaking
* **Target Pengguna:** Peserta didik SMA Kelas XI (Fase F, usia 16–17 tahun) dan Guru Bahasa Inggris.
* **Mata Pelajaran & Topik:** Bahasa Inggris Tingkat SMA – Materi *Analytical Exposition Text* (Menyampaikan Pendapat dan Argumen Lisan).
* **Capaian Pembelajaran (CP Fase F - Menyimak & Berbicara):** Peserta didik menggunakan bahasa Inggris untuk berkomunikasi dengan guru, teman sebaya, dan orang lain dalam berbagai macam situasi dan tujuan, serta menggunakan dan merespons pertanyaan terbuka untuk mempertahankan percakapan dan diskusi.
* **Tujuan Pembelajaran (TP):** Peserta didik mampu menyampaikan pendapat dan argumen lisan secara runtut dengan pelafalan (*pronunciation*) dan intonasi yang tepat terkait isu aktual.
* **Pembuat / Pengembang:** Muh. Ikhsan Nur (Program 10.000 Karya Digital Guru 2026 - Dinas Pendidikan Provinsi Sulawesi Selatan).

---

## 2. Arsitektur Desain & UI/UX (Mobile Android Style)
* **Layout:** *Mobile-first container* (maksimal lebar `480px` di desktop agar menyerupai layar smartphone Android, namun *full-width* `100vw` di perangkat HP).
* **Navigasi:** Gunakan **Bottom Navigation Bar** khas aplikasi Android dengan 5 tab utama + 1 halaman profil/info di pojok kanan atas:
  1. `Home` (Beranda & Progress Siswa)
  2. `Expressions` (Bank Ungkapan)
  3. `Mimic` (Latihan Menyimak & Meniru)
  4. `Quiz` (Kuis Kosakata & Pelafalan)
  5. `SpeakUp` (Studio Rekaman & Tantangan Berbicara)
  6. `Reflect` (Refleksi Diri & Umpan Balik)
* **Palet Warna:** Modern, edukatif, dan ramah remaja SMA:
  * Primary: `#1E3A8A` (Deep Indigo Blue)
  * Secondary: `#0EA5E9` (Sky Blue)
  * Accent: `#F59E0B` (Amber Gold untuk lencana/skor)
  * Background: `#F8FAFC` (Soft Slate White)
* **Penyimpanan Data:** Gunakan `localStorage` untuk menyimpan nama siswa, kelas, skor kuis, daftar rekaman audio, dan status penyelesaian materi agar progres tidak hilang saat aplikasi ditutup.

---

## 3. Spesifikasi 5 Fitur Utama (Fungsional & Interaktif)

### Fitur 1: Expression Bank (Bank Ungkapan & Materi Analytical Exposition)
* **Konten:**
  * Penjelasan singkat struktur *Analytical Exposition* (*Thesis, Arguments, Reiteration*) dalam bahasa yang mudah dipahami siswa SMA.
  * Kumpulan kartu interaktif (*Flashcards*) berisi ungkapan kunci (*Useful Expressions*):
    * *Stating an Opinion* (e.g., *"In my humble opinion..."*, *"I strongly believe that..."*)
    * *Presenting Arguments* (e.g., *"First of all..."*, *"Furthermore, research shows..."*)
    * *Agreeing & Disagreeing Politely* (e.g., *"I see your point, however..."*)
    * *Concluding / Reiteration* (e.g., *"In conclusion, it is clear that..."*)
* **Interaktivitas:**
  * Setiap kalimat memiliki tombol **Audio Speaker (Text-to-Speech)** menggunakan `window.speechSynthesis` (bahasa `en-US` / `en-GB`) dengan pengaturan kecepatan normal (`1.0x`) dan lambat (`0.75x`) agar siswa dapat mendengar pelafalan penutur asli secara langsung.
  * Fitur filter berdasarkan kategori ungkapan dan tombol *Bookmark* untuk menyimpan ungkapan favorit.

### Fitur 2: Watch & Mimic (Latihan Shadowing & Pelafalan)
* **Konten:** 3 studi kasus isu aktual remaja SMA dalam bentuk monolog *Analytical Exposition* pendek (durasi 45–60 detik per topik), lengkap dengan **Transkrip Teks** dan **Terjemahan Bahasa Indonesia** yang bisa disembunyikan/ditampilkan (*toggle*):
  1. *Topic 1: Why Social Media Should Be Used Wisely by Teenagers*
  2. *Topic 2: The Importance of Mental Health Awareness in High School*
  3. *Topic 3: Why Plastic Waste Must Be Banned in School Canteens*
* **Interaktivitas:**
  * Pemutar audio/simulasi penutur asli (menggunakan `speechSynthesis` dengan *highlight* per kalimat yang sedang dibacakan).
  * **Live Pronunciation Checker (Speech-to-Text):** Siswa menekan tombol mikrofon (`webkitSpeechRecognition` / `SpeechRecognition` API), membaca kalimat yang tampil di layar, dan aplikasi langsung mencocokkan teks hasil ucapan siswa dengan teks asli serta memberikan **Skor Akurasi Pelafalan (0–100%)** dan menandai kata yang masih kurang tepat.

### Fitur 3: Vocab & Pronunciation Quiz (Kuis Interaktif)
* **Konten:** 10 soal interaktif seputar kosakata *Analytical Exposition* (*academic vocabulary*, *connectives/conjunctions*, dan *listening comprehension*).
* **Interaktivitas:**
  * Tipe soal campuran: Pilihan Ganda berbasis teks dan Pilihan Ganda berbasis audio (siswa mendengarkan kata/kalimat lalu memilih jawaban yang tepat).
  * Umpan balik instan (benar/salah beserta pembahasan singkat), hitung mundur waktu opsional, sistem poin/skor, dan sertifikat mini digital di akhir kuis jika skor $\ge 75$.

### Fitur 4: SpeakUp Challenge (Studio Rekaman Argumen Lisan)
* **Konten:** Pemilihan topik tantangan berbicara (*Prompt Cards*) disertai kerangka panduan (*Guided Outline*: Thesis, Argument 1, Argument 2, Conclusion) untuk membantu siswa menyusun draf singkat sebelum merekam.
* **Interaktivitas:**
  * **Perekam Suara Bawaan (MediaRecorder API):** Tombol *Start Recording*, *Pause*, dan *Stop* dengan visualizer gelombang suara sederhana dan penghitung durasi (target 1–2 menit).
  * Siswa dapat memutar ulang (*playback*) hasil rekaman suaranya sendiri, mengunduh file audio (`.webm`/`.wav`) untuk dikirim ke Google Classroom/WhatsApp guru, atau menyimpannya ke dalam **Galeri Rekaman Saya** di aplikasi.
  * **AI Speaking Coach (Simulasi / Integrasi Gemini):** Fitur analisis transkrip otomatis (dari ucapan siswa saat merekam) yang mengevaluasi penggunaan *expression*, kelancaran jumlah kata per menit (*WPM*), dan memberikan saran perbaikan.

### Fitur 5: Reflection Corner (Refleksi Diri & Rubrik Penilaian)
* **Konten:**
  * **Self-Assessment Checklist:** Kuesioner interaktif skala 1–5 untuk mengukur tingkat kepercayaan diri siswa sebelum dan sesudah menggunakan aplikasi.
  * **Rubrik Penilaian Speaking SMA:** Transparansi kriteria penilaian guru (*Fluency, Pronunciation, Vocabulary, Content/Argument*).
  * **Laporan Progres Siswa:** Ringkasan otomatis aktivitas siswa (jumlah ungkapan dipelajari, akurasi *mimic*, skor kuis, dan jumlah rekaman *SpeakUp*) yang dapat diekspor/disalin sebagai laporan teks untuk diserahkan kepada guru (**Muh. Ikhsan Nur**).

---

## 4. Ketentuan Teknis Eksekusi (Single-File / React App)
1. Pastikan seluruh kode bebas dari error *runtime* dan menangani *fallback* dengan anggun apabila browser/perangkat tertentu belum mendukung `SpeechRecognition` (sediakan tombol simulasi/input manual sebagai cadangan).
2. Gunakan ikon dari `lucide-react` untuk seluruh elemen antarmuka agar tajam dan ringan.
3. Buat data dummy/awal yang kaya, edukatif, dan autentik untuk kelas XI SMA sehingga aplikasi langsung siap digunakan tanpa perlu konfigurasi database eksternal.
4. Sertakan tombol **"Install App (Android)"** / panduan singkat menambahkan ke layar utama (*Add to Home Screen*) pada halaman Beranda.
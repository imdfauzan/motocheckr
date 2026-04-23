# Blueprint MotoCheckr
## General Overview: MotoCheckr Application
MotoCheckr adalah aplikasi manajemen kendaraan cerdas yang dirancang untuk memantau efisiensi bahan bakar dan jadwal perawatan motor secara presisi. Aplikasi ini tidak hanya mencatat konsumsi BBM, tetapi juga membandingkan performa asli kendaraan pengguna dengan data teknis resmi pabrikan seperti rasio kompresi dan klaim konsumsi KM/Liter.

- Konsep Utama & Fitur Unggulan
    - Intelligence Maintenance: Sistem pengingat servis otomatis (Ganti Oli, Injeksi, CVT/Rantai) yang menyesuaikan logikanya berdasarkan tipe transmisi motor.
    - Premium Visuals: Antarmuka modern minimalis menggunakan desain Glassmorphism, sudut tumpul (Rounded Corners), dan foto motor sebagai latar belakang dashboard yang dinamis.
    - Seamless Interaction: Input data yang cepat melalui 3/4 Modal Bottom Sheet (overlay) dan fitur OCR (Google ML Kit) untuk memindai struk bensin.
    - Quick Access: Dukungan widget home screen untuk pengisian log instan tanpa harus membuka aplikasi penuh.

- Arsitektur & Tech Stack
    - Architecture Pattern: Menerapkan MVVM (Model-View-ViewModel) dengan Repository Pattern.
    - Offline-First Approach: Menggunakan Room Database sebagai Single Source of Truth (SSOT) agar aplikasi tetap fungsional di area SPBU yang minim sinyal, dengan Firebase (Firestore & Storage) sebagai cadangan data cloud dan penyimpanan aset.
    - UI Framework: Jetpack Compose dengan Material 3 untuk UI deklaratif yang responsif dan estetis.

- Roadmap Pengembangan (Fase 1-5)
    - Fase 1 (Backend Storage): Pembangunan pondasi database lokal (Room) dan struktur cloud (Firestore).
    - Fase 2 (UI Architecture): Setup Dependency Injection (Hilt), tema aplikasi, dan kerangka desain Glassmorphism.
    - Fase 3 (Core UI & Logic): Implementasi Dashboard utama, mesin penghitung efisiensi, dan Modal Overlay input.
    - Fase 4 (Advanced Engine): Integrasi sistem OCR, logika pengingat servis prediktif, dan sinkronisasi berkala.
    - Fase 5 (Widget): Pembuatan widget interaktif menggunakan Jetpack Glance untuk akses cepat.

## Fase 1: Logic Backend & Storage (Data Infrastructure)
Fokus pada sinkronisasi data antara Cloud (Firebase) dan Local (Room) untuk memastikan aplikasi tetap responsif tanpa koneksi internet.

### A. Firestore Schema (Global)
Koleksi vehicle_catalog harus menjadi referensi utama yang mencakup spesifikasi teknis motor secara mendalam, Bisa add/switch >1 kendaraan.

- Collection: vehicle_catalog
    - id: String (Document ID)
    - brand: String (e.g., "Honda", "Yamaha")
    - model: String (e.g., "Vario", "CBR")
    - cc: Double (e.g., 160)
    - transmission: String ("Matic" | "Manual")
    - compression: Double (e.g., 12.0)
    - officialavgkml: Double (e.g., 45.5)
    - officialphotourl: String (Firebase Storage)
- Collection: users (Private)
    - Sub-collection: user_vehicles
        - nickname: String
        - last_oil_change_odo: Int
        - last_service_odo: Int
    - Sub-collection: fuel_logs
        - odometer: Int
        - liters: Double
        - price_per_liter: Int
        - timestamp: Timestamp

### B. Skema Room (Local Database)
Room bertindak sebagai Single Source of Truth. Aplikasi harus bersifat Offline-First. Data dari Firestore disinkronkan periodically saat online ke Room agar performa tetap kencang saat di SPBU.

- Entity VehicleProfile: Menyimpan profil motor aktif.
- Entity FuelLogProfile: Menyimpan riwayat pengisian BBM.
- Entity MaintenanceLog: Menyimpan pengingat servis (Oli, Oli Gardan, Transmisi).
    - id: Long (Primary Key)
    - vehicle_id: String
    - type: String ("EngineOil", "GearOil", "Transmission")
    - last_km: Int
    - interval_km: Int (Default: EngineOil 2000, GearOil 8000, Transmission 5000. User bisa menentukan Intervalnya)

## Fase 2: Arsitektur Engine & Front-End Structure
Menerapkan pola desain modern dengan estetika minimalis dan glassmorphism. Fokus pada pengalaman pengguna yang seamless

### A. Core Architecture (MVVM)
- Repository Pattern: Mengelola alur data antara Firestore (Remote) dan Room (Local).
- Dependency Injection (Hilt): Mengatur instance database dan API agar kode bersih.
- State Management: Menggunakan `StateFlow` untuk mengirim data dari ViewModel ke UI secara real-time.
- ViewModel: Menghitung logika efisiensi BBM dan sisa KM menuju servis.
- Repository: Mengatur kapan data diambil dari Firebase vs Room.

### B. UI/UX Style Guide
- Background: Foto motor user/pabrikan dengan efek transparan (Alpha 0.5) dan Blur (Glassmorphism).
- Shape: Gunakan `RoundedCornerShape(24.dp)` atau lebih besar untuk kesan tidak lancip.
- Visual Effect: Implementasi Glassmorphism menggunakan `Modifier.background` dengan warna semi-transparan (Alpha 0.4 - 0.7) dan Blur Effect pada layer di bawahnya.
- Color Palette: Fokus pada 3 warna utama (misal: Deep Charcoal, Soft Silver, dan Accent Color seperti Electric Blue atau Crimson).
- Overlay Logic: Input log bensin menggunakan `ModalBottomSheet` dari Material 3 yang muncul 3/4 layar dari bawah, sehingga user tidak kehilangan konteks dashboard.

### C. Maintenance Reminder Logic (The Engine)
Logika ini akan berjalan setiap kali user menginput Odometer baru di `ModalBottomSheet`.
```
NextService = LastServiceKM + IntervalKm
```
## Fase 3: Logic & Engine Front End (Interaction Layer)
Fokus pada pengolahan data menjadi informasi visual yang intuitif dengan sentuhan desain modern.
### A. Dashboard Engine
- Fuel Efficiency Calculation: Mengolah selisih Odometer dibagi jumlah liter untuk mendapatkan $Avg_{User}$.
- Comparison Logic: Menampilkan persentase efisiensi dengan membandingkan $Avg_{User}$ terhadap official_avg_km_l dari katalog pabrikan.
- Real-time State: Menggunakan StateFlow agar data di dashboard langsung berubah begitu user menutup Modal Bottom Sheet.
### B. Front End Implementation (The Visuals)
- Minimalist Dashboard:
    - Background: Foto motor (pabrikan/pribadi) dengan efek Blur dan Alpha transparan untuk menjaga keterbacaan teks. Foto motor dari `vehicle_catalog` atau galeri user dimuat menggunakan library Coil.
    - Glassmorphism Layer: Di atas foto, terdapat layer Box dengan Modifier.blur() dan warna latar belakang transparan (Alpha 0.4) untuk menaruh kartu statistik.
    - Shapes: Menggunakan RoundedCornerShape(28.dp) untuk semua kartu dan tombol (tidak ada sudut lancip).
    - Color Palette: Terbatas pada 2-4 warna utama (misal: Dark Mode dengan aksen warna sesuai motor).
- The "3/4 Overlay" Input:
    - Implementasi `ModalBottomSheet` (Material 3) yang muncul dari bawah menutupi 3/4 layar.
    - Berisi field Odometer, Liter, dan tombol "Scan Struk".
    - Menggunakan efek Glassmorphism (semi-transparan dengan background blur) pada panel overlay.

### Fase 4: Advanced Features & Synchronization
Menambahkan kecerdasan pada aplikasi dan memastikan data tetap aman di Cloud.
#### A. Intelligent Maintenance Alerts
- Predictive Reminders:
    - Ganti Oli: Alert saat interval > 2.000 KM.
    - Servis Injeksi: Pengingat opsional berbasis KM yang ditentukan user (misal 10.000 KM).
    - CVT/Rantai: Jika CVT, ingatkan cek V-Belt; jika Manual, ingatkan pelumasan rantai.
- Motor Health Score: Skor visual (0-10) berdasarkan deviasi konsumsi BBM; jika terlalu boros dibanding klaim pabrikan, skor akan menurun.
#### B. OCR & Synchronization
- Google ML Kit OCR: Mengekstrak angka liter dan total harga secara otomatis dari foto struk SPBU (hanya aktif saat online).
- WorkManager Sync: Melakukan sinkronisasi periodik antara Room (Local) ke Firestore (Cloud) di background untuk menjaga integritas data.
### Fase 5: Quick Access Widget
Mempermudah input data tanpa harus membuka aplikasi penuh, sangat berguna saat berada di antrean SPBU.
- Widget tidak membuka aplikasi secara penuh, melainkan langsung memicu ModalBottomSheet di atas Dashboard.
- Data yang diinput via Widget harus segera ditulis ke Room Database (Offline-First) sebelum mencoba sinkronisasi ke Firebase.
#### A. Jetpack Glance Widget
- Quick Add Widget: Widget di home screen dengan tombol cepat untuk memicu Modal Bottom Sheet atau input data instan.
- Quick Stats: Menampilkan Odometer terakhir dan estimasi KM menuju jadwal ganti oli berikutnya.
- Direct-to-Room Write: Widget berkomunikasi langsung dengan Room Database agar input terasa instan meski tanpa internet.

---

Flow Sementara Aplikasi:
```mermaid
flowchart TD
    %% Entry Points
    Start([Buka App]) --> IsFirstTime{Perdana Membuka?}
    Widget[Klik Quick Add Widget] --> Overlay
    
    %% Onboarding Flow
    IsFirstTime -- Yes --> Welcome[Welcome Screen]
    Welcome --> SetupProfile[/Input Profil Motor & Odometer Terakhir/]
    SetupProfile --> SaveLocal[Simpan ke Room & Sync ke Firebase]
    SaveLocal --> Dashboard

    %% Main Dashboard
    IsFirstTime -- No --> Dashboard[Dashboard: Stats & Health Score]
    Dashboard --> ViewVisuals[Tampilkan Foto Motor & Glassmorphism UI]
    
    %% Interaction: Input Log
    Dashboard --> AddTrigger{Klik Tambah Log}
    AddTrigger --> Overlay[3/4 Modal Bottom Sheet]
    
    %% Input Logic
    Overlay --> InputMethod{Pilih Metode}
    InputMethod -- Manual --> ManualInput[/Isi Odo, Liter, & Harga/]
    InputMethod -- OCR --> ScanStruk[Ambil Foto Struk via Google ML Kit]
    ScanStruk --> ExtractData[/Ekstrak Liter & Harga Otomatis/]
    ExtractData --> ManualInput
    
    %% Engine Logic
    ManualInput --> CalcEngine[Hitung Avg BBM & Cek Jadwal Servis]
    CalcEngine --> CheckService{Odo > Jadwal Servis?}
    
    %% Maintenance Alerts
    CheckService -- Yes --> ShowAlert[Tampilkan Alert: Ganti Oli / CVT / Rantai]
    CheckService -- No --> UpdateDB[Update Room & Sync Background]
    ShowAlert --> UpdateDB
    
    %% Exit Flow
    UpdateDB --> Dashboard
    
    %% Styling
    style Dashboard fill:#f9f,stroke:#333,stroke-width:2px
    style Overlay fill:#bbf,stroke:#333,stroke-width:2px
    style ShowAlert fill:#f66,stroke:#333,stroke-width:2px
```
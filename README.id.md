# ilham-news

[English](README.md) | Bahasa Indonesia

Aplikasi pembaca berita berbasis [NewsAPI](https://newsapi.org) untuk tech test Android Engineer Alfagift (Opsi 2).
Kotlin, Jetpack Compose, offline-first dengan Room dan Paging 3.

## Screenshot

| Kategori | Sources (search) | Artikel |
|---|---|---|
| <img src="docs/screenshots/categories.png" width="240"> | <img src="docs/screenshots/sources-search.png" width="240"> | <img src="docs/screenshots/articles.png" width="240"> |

| Reader | Offline, list dari cache | Source kosong |
|---|---|---|
| <img src="docs/screenshots/reader.png" width="240"> | <img src="docs/screenshots/offline.png" width="240"> | <img src="docs/screenshots/empty.png" width="240"> |

## Fitur

- **Kategori → Sources → Artikel → Reader.** Tujuh kategori tetap, daftar source di tiap kategori, artikel dari
  satu source, dan artikel lengkap di WebView (buka di browser; tombol back menelusuri riwayat halaman dulu).
- **Search** di Sources dan Artikel. Sources dicari offline di Room; artikel dicari di server. Mengetik menunggu
  jeda 500 ms, mengosongkan kotak search langsung jalan, dan query yang sama tidak memuat ulang.
- **Infinite scroll** dengan footer Retry kalau halaman berikutnya gagal, plus pull to refresh di Artikel.
- **Offline-first.** List dibaca dari Room. Kalau refresh gagal padahal ada data tersimpan, list tetap tampil dan
  banner menjelaskan alasannya. Begitu perangkat online lagi, load yang gagal diulang otomatis. Tap artikel saat
  offline menampilkan pesan, bukan membuka reader yang pasti gagal.
- **Tampilan error** untuk tidak ada koneksi, API key kosong atau salah, rate limit, dan hasil kosong.
- Crossfade antara loading, error, kosong, dan list; banner offline muncul dan hilang dengan animasi; thumbnail
  muncul dengan fade.

## Setup

1. Daftar API key gratis di [newsapi.org/register](https://newsapi.org/register).
2. Tambahkan ke `local.properties` di root project (file ini di-gitignore):
   ```properties
   newsApiKey=key_kamu
   ```
3. Build dan install dengan JDK 17+:
   ```bash
   ./gradlew installDebug
   ```

Min SDK 24, target SDK 37. Tanpa key, atau key salah, app menampilkan pesan setup, bukan crash.

## Arsitektur

Clean architecture dalam satu module. Dependency mengarah ke dalam: `presentation` dan `data` sama-sama
bergantung pada `domain`, dan `domain` tidak bergantung pada apa pun yang khusus Android.

```
presentation ──▶ domain ◀── data
   (Compose,      (model,       (Retrofit, Room,
    ViewModel)     use case,     RemoteMediator)
                   interface
                   repository)
```

| Package | Isi |
|---|---|
| `data/remote` | `NewsApi` (Retrofit), DTO, `ErrorMapper` (body error NewsAPI → `NewsError`) |
| `data/local` | `NewsDatabase`; `base/BaseDao`, `dao/`, `entity/` |
| `data/paging` | `SourcesRemoteMediator`, `ArticlesRemoteMediator` |
| `data/mapper`, `data/repository` | Mapping DTO ↔ entity ↔ domain, implementasi repository |
| `domain/model`, `domain/usecase` | `Article`, `Source`, `Category`, `NewsError`; `GetSourcesUseCase`, `GetArticlesUseCase` |
| `presentation/base` | `BaseViewModel` (state immutable + event sekali jalan), `ScreenHost` |
| `presentation/common` | UI bersama: scaffold, kotak search, state list, footer paging |
| `presentation/screen/*` | Satu `Screen` + `ViewModel` per layar: categories, sources, articles, reader |
| `di/`, `core/` | Module Hilt; `NetworkMonitor` |

**Alur data.** Room adalah single source of truth. UI mengambil halaman dari `PagingSource` Room; `RemoteMediator`
mengambil data dari NewsAPI lalu menulisnya ke Room. Layar tidak pernah membaca network secara langsung.

## Tech stack

| Kebutuhan | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation 3 (route bertipe `NavKey`) |
| DI | Hilt (assisted injection untuk argumen route) |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Penyimpanan | Room |
| Paging | Paging 3 dengan `RemoteMediator` |
| Gambar | Coil 3 |
| Async | Coroutines, Flow |
| Test | JUnit 4, Robolectric, MockWebServer, Compose UI test, `paging-testing` |

## Cache dan offline

| | Sources | Artikel |
|---|---|---|
| Diambil | Satu kategori penuh dalam satu request | 20 per halaman |
| Di-cache per | Kategori | Source + query (tiap search punya list sendiri) |
| Dianggap segar | 24 jam | 15 menit |
| Search | SQL `LIKE` di Room, jalan offline | `q` NewsAPI, hasilnya di-cache seperti list lain |

- Refresh mengganti halaman pertama di cache dalam satu transaksi, dan hanya setelah request berhasil.
  Refresh yang gagal membiarkan list lama tetap tampil.
- Pull to refresh selalu ke network, mengabaikan batas 15 menit.
- `NetworkMonitor` memantau default network. Saat berubah dari offline ke online, `retry()` dipanggil pada list
  yang sedang tampil.

## Penanganan error

| Kasus | Yang dilihat user |
|---|---|
| Offline, belum ada cache | Pesan layar penuh dengan Retry |
| Offline, list ada di cache | List, dengan "You're offline. Showing saved results." |
| Online lagi | Load yang gagal diulang otomatis |
| API key kosong atau salah | Pesan setup layar penuh, tanpa Retry (mengulang tidak akan membantu) |
| Kena rate limit | Pesan, atau list dari cache dengan banner |
| Batas hasil free plan tercapai | List berakhir; tidak ditampilkan sebagai error |
| Halaman berikutnya gagal | Footer Retry di bawah list |
| Search tidak ketemu | "No results for "…"" |
| Artikel di-tap saat offline | Snackbar; reader tidak dibuka |
| Halaman artikel gagal dimuat | Error dengan Retry di dalam reader |

NewsAPI memakai status HTTP yang sama untuk beberapa kasus (401 untuk key kosong maupun salah, 429 untuk dua
batas berbeda), jadi error dipetakan dari field `code` di body response.

## Testing

```bash
./gradlew testDebugUnitTest
```

72 test, semuanya di JVM (tidak perlu emulator):

- **Remote mediator** (Robolectric + Room in-memory): refresh mengganti cache, refresh gagal mempertahankannya,
  append, akhir list, batas free plan, TTL skip/launch, cache search terpisah, artikel yang dihapus dilewati.
- **Mapping error** (MockWebServer dengan body error asli NewsAPI).
- **ViewModel** (`StandardTestDispatcher`): debounce, clear langsung jalan, query sama tidak memuat ulang, reader
  tidak dibuka saat offline.
- **Deteksi reconnect**: hanya offline → online yang memicu retry.
- **Keputusan state list** (`listContent`): tidak ada kedipan layar kosong saat Room membaca ulang setelah refresh.
- **Compose UI**: klik kategori, Retry tampil atau disembunyikan sesuai error, banner cache, search kosong,
  footer append, tombol back di reader, dan dua tap saat transisi layar hanya membuka satu layar.
- **WebView client reader**: halaman gagal dianggap error, gambar rusak di halaman tidak, link web tetap di
  reader, skema lain dibuka di app-nya.

## Catatan NewsAPI dan trade-off

- **Batas free plan.** 100 request per hari, dan `/everything` maksimal 100 hasil per query. Paging diatur supaya
  satu search hanya memakan satu request (`initialLoadSize` = ukuran halaman); kalau batasnya tercapai, list berakhir.
- **Search mencocokkan kata utuh.** `/everything` tidak menemukan "kaller" kalau yang diketik "kalle". App
  menambahkan `*` ke kata terakhir supaya kata yang sedang diketik cocok sebagai awalan. `*` tidak terdokumentasi;
  ada catatan di kode (`ArticlesRemoteMediator`) untuk menghapusnya kalau API mulai menolaknya.
- **Konten terpotong.** NewsAPI memotong `content` jadi 200 karakter, jadi artikel lengkap dibuka di WebView dan
  butuh koneksi; list-nya sendiri tetap jalan offline, dan tap artikel saat offline memberi tahu hal itu alih-alih
  membukanya.
- **Beberapa source tidak mengembalikan artikel.** Untuk beberapa source, NewsAPI melaporkan `totalResults` besar
  tapi array `articles` kosong (Engadget saat README ini ditulis), atau tidak ada sama sekali (Ars Technica).
  App menampilkan state kosong; tidak ada yang bisa diperbaiki di sisi client.
- **Top headlines tidak dipakai.** `/top-headlines?sources=` sempat dicoba sebagai tab kedua. Isinya per source
  tidak konsisten (feed BuzzFeed berisi seksi Meksiko berbahasa Spanyol, sudah tiga minggu), dan `sources` tidak
  bisa digabung dengan `country` untuk memperbaikinya, jadi app hanya memakai `/everything`.
- **Dilewati:** pembersihan cache search lama, dan layout two-pane untuk tablet (grid kategori sudah menyesuaikan
  jumlah kolom dengan lebar layar).

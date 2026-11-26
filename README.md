# 🚇 Paris Metro Path Finder

![Java](https://img.shields.io/badge/Language-Java-orange)
![Project Type](https://img.shields.io/badge/Type-Academic%20Project-blue)
![Status](https://img.shields.io/badge/Status-Completed-success)

> [!NOTE]
> **Yasal Uyarı / Disclaimer:** Bu proje, okul kapsamında geliştirilmiş bir ödev projesidir. Ticari kullanım amacı taşımamaktadır. / This is an academic project developed for educational purposes.

## 📖 Proje Hakkında (About the Project)
[English description below]

Paris Metro Path Finder, Paris RER ve Metro ağını modelleyen ve kullanıcıların iki istasyon arasındaki en uygun rotayı bulmasını sağlayan gelişmiş bir Java uygulamasıdır. Proje, gerçek dünya verilerini (`Paris_RER_Metro_v2.csv`) kullanarak çizge (graph) veri yapıları ve arama algoritmaları üzerinde çalışır.

Bu uygulamanın temel amacı, yönlü ağırlıklı çizgeler (directed weighted graphs) üzerinde **Dijkstra** ve **BFS (Breadth-First Search)** algoritmalarının pratik uygulamalarını göstermektir.

---

## 🚀 Özellikler (Features)

*   **⚡ En Kısa Süre Hesaplama (Minimum Time):** Dijkstra algoritması kullanılarak, istasyonlar arasındaki seyahat sürelerini ağırlık olarak alır ve en hızlı rotayı bulur.
*   **🛑 En Az Durak Hesaplama (Fewer Stops):** Genişlik Öncelikli Arama (BFS) kullanılarak, aktarma ve durak sayısını minimize eden rotayı bulur.
*   **📊 Otomatik Performans Testi:** Uygulama açılışta `Test100.csv` dosyasındaki 100 farklı senaryoyu çalıştırarak algoritmanın ortalama tepki süresini ölçer.
*   **🗺️ Gerçek Veri Seti:** Paris toplu taşıma ağının gerçek durak, hat ve süre bilgilerini işler.
*   **🛡️ Hata Yönetimi:** Geçersiz istasyon isimleri veya hatalı girişlere karşı kullanıcıyı uyarır.

---

## 🛠️ Teknik Detaylar (Technical Details)

### Kullanılan Algoritmalar
1.  **Dijkstra Algoritması (En Kısa Süre):**
    *   Ağırlıklı graflarda en kısa yolu bulmak için kullanılır.
    *   Bu projede "ağırlık" (weight), iki durak arasındaki seyahat süresidir.
    *   `PriorityQueue` kullanılarak en düşük maliyetli düğümler önceliklendirilir.

2.  **Breadth-First Search (BFS) (En Az Durak):**
    *   Ağırlıksız (veya eşit ağırlıklı) graflarda en kısa yolu (en az kenar sayısı) bulmak için kullanılır.
    *   Bu projede her durak bir düğüm (vertex), her bağlantı bir kenar (edge) olarak kabul edilir.

### Sınıf Yapısı (Key Classes)
*   `DirectedGraph`: Çizge veri yapısını ve algoritmaları (Dijkstra, BFS) barındırır.
*   `Vertex`: İstasyonları temsil eder. İstasyon adı, ID'si ve komşuluk ilişkilerini tutar.
*   `Edge`: İki istasyon arasındaki bağlantıyı ve bu bağlantının ağırlığını (süre) temsil eder.
*   `Main`: Dosya okuma (`CSV`), veri işleme ve kullanıcı arayüzü (CLI) işlemlerini yönetir.

---

## 💻 Kurulum ve Kullanım (Installation & Usage)

### Gereksinimler
*   Java Development Kit (JDK) 8 veya üzeri.

### 1. Projeyi Klonlayın
```bash
git clone https://github.com/muhammedazimov/paris-metro-pathfinder.git
cd paris-metro-pathfinder
```

### 2. Derleyin
Kodları derlemek için `bin` klasörü oluşturup `javac` komutunu çalıştırın:
```bash
mkdir -p bin
javac -d bin src/*.java
```

### 3. Çalıştırın
```bash
java -cp bin Main
```

### 4. Örnek Senaryo
Uygulama çalıştığında sizden sırasıyla şunları isteyecektir:
1.  **Başlangıç İstasyonu:** (Örn: `Bastille`)
2.  **Varış İstasyonu:** (Örn: `Nation`)
3.  **Tercih:**
    *   `0`: En Az Durak
    *   `1`: En Kısa Süre

**Çıktı:**
```text
Write origin station : 
Bastille
Write destination station : 
Nation
Write preferation '0' if you want to go fewer stops, '1' if you want to go minimum time : 
1

Origin: Bastille
Destination : Nation
Preferation: Minimum Time

Shortest path from Bastille to Nation:
Line: 1 
Bastille -> Nation (3 Stations)
Total Arrival Time: 4 minutes
```

---

## 🇬🇧 English Description

Paris Metro Path Finder is an advanced Java application designed to model the Paris RER and Metro network, enabling users to find optimal routes between stations. It processes real-world data (`Paris_RER_Metro_v2.csv`) to demonstrate the practical application of graph data structures and search algorithms.

### Key Algorithms
*   **Dijkstra's Algorithm:** Used for the "Minimum Time" feature to calculate the fastest path based on travel duration weights.
*   **Breadth-First Search (BFS):** Used for the "Fewer Stops" feature to minimize the number of nodes visited.

### Usage
Compile and run the project using standard Java commands provided in the installation section above. Input the origin and destination stations exactly as they appear in the Paris Metro network names.

---

## 📂 Dosya Yapısı (File Structure)

```
paris-metro-pathfinder/
├── src/                        # Java Kaynak Kodları (Source Code)
│   ├── Main.java               # Giriş noktası ve UI
│   ├── DirectedGraph.java      # Graf yapısı ve algoritmalar
│   ├── Vertex.java             # Düğüm (İstasyon) sınıfı
│   ├── Edge.java               # Kenar (Bağlantı) sınıfı
│   └── ... (Helper interfaces)
├── Paris_RER_Metro_v2.csv      # Metro Ağı Verisi
├── Test100.csv                 # Performans Test Verisi
├── README.md                   # Dokümantasyon
└── .gitignore                  # Git konfigürasyonu
```

## 👨‍💻 Geliştirici (Developer)

*   **Muhammed Azimov** - [GitHub Profil](https://github.com/muhammedazimov)

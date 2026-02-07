# Paris Metro Patika Bulucu (Paris Metro Path Finder)

[English below]

Bu proje, Paris Metro RER ağında iki istasyon arasındaki en kısa süreli veya en az duraklı rotayı bulan bir Java uygulamasıdır. `Paris_RER_Metro_v2.csv` dosyasındaki gerçek metro verilerini kullanarak çalışır.

> [!NOTE]
> Bu proje, okul kapsamında geliştirilmiş bir ödev projesidir. Ticari kullanım amacı taşımamaktadır.

## Özellikler
- **En Kısa Süre (Minimum Time):** İki istasyon arasındaki en hızlı rotayı hesaplar.
- **En Az Durak (Fewer Stops):** İki istasyon arasındaki en az duraklı rotayı hesaplar.
- **Otomatik Test:** Başlangıçta `Test100.csv` dosyasındaki senaryoları çalıştırarak ortalama hesaplama süresini gösterir.

## Kurulum ve Çalıştırma

### Gereksinimler
- Java Development Kit (JDK) 8 veya üzeri.

### Derleme
Proje dizininde bir terminal açın ve kaynak kodları derleyin:
```bash
mkdir -p bin
javac -d bin src/*.java
```

### Çalıştırma
Derlenen projeyi çalıştırmak için:
```bash
java -cp bin Main
```

### Kullanım
1. Uygulama başlatıldığında otomatik olarak performans testlerini çalıştırır.
2. Ardından sizden **Başlangıç (Origin)** ve **Varış (Destination)** istasyonlarını girmenizi ister.
3. Tercihinizi seçin:
   - `0`: En az durak (Fewer Stops)
   - `1`: En kısa süre (Minimum Time)

**Örnek:**
```
Write origin station : 
Bastille
Write destination station : 
Nation
Write preferation '0' if you want to go fewer stops, '1' if you want to go minimum time : 
1
```

---

# Paris Metro Path Finder

This project is a Java application that finds the route with the minimum time or fewer stops between two stations in the Paris Metro RER network. It uses real metro data provided in `Paris_RER_Metro_v2.csv`.

> [!NOTE]
> This is an academic project developed for educational purposes. It is not intended for commercial use.

## Features
- **Minimum Time:** Calculates the fastest route between two stations.
- **Fewer Stops:** Calculates the route with the minimum number of stops.
- **Automated Testing:** Runs scenarios from `Test100.csv` at startup to display average calculation time.

## Setup and Run

### Requirements
- Java Development Kit (JDK) 8 or higher.

### Compilation
Open a terminal in the project directory and compile the source code:
```bash
mkdir -p bin
javac -d bin src/*.java
```

### Execution
To run the compiled project:
```bash
java -cp bin Main
```

### Usage
1. The application runs performance tests automatically upon startup.
2. It will then ask for **Origin** and **Destination** stations.
3. Select your preference:
   - `0`: Fewer Stops
   - `1`: Minimum Time

**Example:**
```
Write origin station : 
Bastille
Write destination station : 
Nation
Write preferation '0' if you want to go fewer stops, '1' if you want to go minimum time : 
1
```

## Files
- `src/`: Java source files.
- `Paris_RER_Metro_v2.csv`: Metro network data (stops, routes, times).
- `Test100.csv`: Test scenarios.
- `walk_edges.txt`: (Optional) Walking connections between stations.

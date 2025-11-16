# 📈 Crypto Price Tracker (Java)

A simple Java console application that fetches **live cryptocurrency prices** and **24h percentage changes** from the CoinGecko API.  
Built to practice **Java fundamentals**, **HTTP networking**, **JSON parsing**, and **clean OOP structure**.

---

## 🚀 Features

- Track multiple cryptocurrencies (BTC, ETH, SOL, ADA, XRP, etc.)
- Fetch **real-time price data** in EUR from the CoinGecko API
- Display 24-hour price change percentages
- Add or remove tracked symbols dynamically
- Clean, object-oriented code structure
- Uses:
  - `HttpClient` (Java 11+)
  - Gson for JSON parsing
  - Collections (`HashSet`, `ArrayList`)
  - Exception handling

---

## 📦 Project Structure

```
.
├── Main.java
└── gson-2.11.0.jar   # dependency (if not using Maven)
```

---

## 🧠 How It Works

### **1. CryptoTracker class**
Handles:
- API calls  
- Parsing JSON  
- Converting raw data into `CryptoPrice` objects  
- Managing the list of tracked symbols  

### **2. CryptoPrice class**
Represents:
- Symbol (e.g., "btc")  
- Full name (e.g., "bitcoin")  
- Price  
- 24h change  

Includes `toString()` formatting for clean output.

### **3. Main class**
Console interface:
- Menu
- User input
- Actions (add coin, remove coin, fetch prices…)

---

## 🔧 Installation & Running

### **1. Download Gson**
```
wget https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar
```

### **2. Compile**
```
javac -cp gson-2.11.0.jar Main.java
```

### **3. Run**
Linux/macOS:
```
java -cp .:gson-2.11.0.jar Main
```

Windows:
```
java -cp ".;gson-2.11.0.jar" Main
```

---

## 📝 Example Output

```
=== Crypto Price Tracker (Java) ===
Using CoinGecko API – prices in EUR
Supported symbols: [btc, eth, sol, ada, xrp]

Menu:
1. Show tracked coins
2. Fetch latest prices
3. Add coin to tracking
4. Remove coin from tracking
5. Exit

Latest Prices:
BTC  (bitcoin):   38750.14 EUR  |  24h: +1.22%
ETH  (ethereum):   2098.31 EUR  |  24h: -0.85%
SOL  (solana):       96.45 EUR  |  24h: +4.20%
```

---

## 💡 Motivation

This project was created to gain experience with Java’s most important concepts:

- Object-oriented programming  
- Working with APIs  
- Network requests using `HttpClient`  
- JSON parsing with Gson  
- Clean separation of responsibilities  
- Managing data with Collections  

Perfect preparation for real-world backend development.

---

## 🧩 Possible Improvements

If you want to extend the project later:

- Save tracked coins to a file  
- Display charts (ASCII or GUI)
- Add more financial metrics (market cap, volume)
- Implement a Spring Boot version with REST endpoints
- Cache API results to reduce requests

---

## 👤 Author

**Simon Nawara**  
Built as part of preparation for a Java technical interview at Sopra Steria.

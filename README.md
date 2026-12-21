This is a Kotlin Multiplatform project targeting Android, iOS, Desktop (JVM), Server.

# RemoteControllerBLE — Мобильный пульт управления RC-машинкой

Кроссплатформенное мобильное приложение на **Kotlin Multiplatform (KMP)** и **Compose Multiplatform (CMP)** для управления радиоуправляемой машинкой на базе **ESP32** по протоколу **Bluetooth Low Energy (BLE)**.

 🔗 **Прошивка машинки (ESP-IDF / FreeRTOS / NimBLE):** [Radio-Car](https://github.com/Alekspa1/Radio-Car)

---

## Возможности
* **Поиск и подключение BLE:** Автоматическое сканирование устройств поблизости с таймаутом (10 сек), фильтрацией безымянных маячков и отслеживанием статуса соединения в реальном времени.
* **Виртуальный джойстик (Canvas):** Плавное дифференциальное («танковое») управление двумя бортами одним пальцем с центральной мертвой зоной (8%) и масштабированием ШИМ под порог страгивания моторов (`100..127`).
* **Непрерывная потоковая передача:** Отправка управляющих пакетов с частотой **20 Гц (каждые 50 мс)** в режиме `WriteWithoutResponse` для минимальной задержки и корректной работы аппаратного Fail-Safe на стороне контроллера.

---

## Протокол обмена данными (BLE GATT)
* **Имя устройства:** `MY_CAR`
* **Service UUID:** `0000ffe0-0000-1000-8000-00805f9b34fb` (`0xFFE0`)
* **Characteristic UUID:** `0000ffe1-0000-1000-8000-00805f9b34fb` (`0xFFE1`, свойства: `WRITE`, `WRITE_NO_RSP`)
* **Формат пакета (2 байта):**
  * `Byte[0]` (`int8_t`): скорость левого борта (`-127..127`)
  * `Byte[1]` (`int8_t`): скорость правого борта (`-127..127`)

---

## Технологический стек
* **Язык и платформа:** Kotlin Multiplatform (Android / iOS ready)
* **UI:** Compose Multiplatform, Material 3, Custom Canvas
* **BLE:** Kable (`com.juul.kable:kable-core`)
* **Асинхронность:** Kotlin Coroutines & Flow (`StateFlow`, `withTimeoutOrNull`)
* **DI и навигация:** Koin, Jetpack Navigation Compose
* **Архитектура:** MVVM + Repository pattern с разделением платформенных зависимостей (`expect`/`actual`)

---

## Скриншоты и демонстрация

| Пульт управления (Виртуальный джойстик) | Поиск и подключение BLE |
| :---: | :---: |
| <img width="280" alt="Пульт управления" src="https://github.com/user-attachments/assets/28672a10-3794-4787-9955-58dde75291d7" /> | <img width="280" alt="Поиск BLE" src="https://github.com/user-attachments/assets/f0930fda-42bc-4f78-9dd9-be1b88fecdee" /> |




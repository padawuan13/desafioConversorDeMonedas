[README.md](https://github.com/user-attachments/files/23428217/README.md)
# 💱 Desafío Conversor de Monedas

Proyecto en **Java 17** desarrollado en **IntelliJ IDEA**, que permite realizar conversiones entre distintas monedas en tiempo real utilizando la **ExchangeRate API**.  
El objetivo fue construir una aplicación de consola funcional, modular y fácil de usar, aplicando buenas prácticas de programación en Java.

---

## 🚀 Funcionalidades principales

- **Conversión de monedas**: calcula el valor entre distintas divisas (USD, CLP, ARS, BRL, BOB, COP).  
- **Interfaz interactiva por consola**: menú con opciones numéricas fáciles de entender.  
- **Nombres legibles**: muestra el nombre completo de las monedas (por ejemplo, *Peso chileno* o *Dólar estadounidense*).  
- **Formato de números chileno**: usa punto como separador de miles y coma decimal, mostrando solo los decimales necesarios.  
- **Actualización de tasas**: permite refrescar las tasas de cambio consultando nuevamente la API.  
- **Historial con marca de tiempo**: guarda cada conversión con fecha y hora.  
- **Registros automáticos**: genera un archivo diario en `logs/` con todas las conversiones y eventos del día.

---

## ⚙️ Tecnologías utilizadas

- **Java JDK 17**
- **IntelliJ IDEA**
- **HttpClient (java.net.http)**
- **Gson (Google)** para procesar JSON
- **ExchangeRate-API** (https://www.exchangerate-api.com/)

---

## 🧠 Aprendizajes aplicados

- Consumo de **API REST** usando `HttpClient`.
- Manejo de **JSON** con la librería Gson.
- Diseño modular mediante clases de servicio y utilidades.
- Implementación de **manejo de errores**, validaciones y **persistencia en archivos**.
- Formateo avanzado con **java.text.DecimalFormat** y **java.time**.

---

## 📌 Autor

**Felipe Andrés Hernández Peña**  
Proyecto académico – *Desafío Conversor de Monedas* 💵  
Alura Latam · 2025

# Modelo entidad-relación de AquaSur

```mermaid
erDiagram
    CLIENTE ||..o{ ORDEN : tiene

    CLIENTE {
        varchar rut PK
        varchar nombres
        varchar apellidos
        varchar telefono
        varchar correo
    }

    ORDEN {
        varchar codigo PK
        varchar rut_cliente FK
        date fecha_ingreso
        string tipo_servicio
        string modalidad
        string estado
        decimal peso_kg
        string categoria
        int cantidad
    }
```

## Reglas del modelo

- Un cliente puede tener cero o más órdenes. Cada orden pertenece a un cliente registrado.
- El RUT identifica al cliente y el código identifica a la orden. La clave foránea `rut_cliente` vincula ambas tablas e impide eliminar un cliente con órdenes asociadas.
- En lavado por peso se guarda `peso_kg`, con un mínimo de 1 kg. `categoria` y `cantidad` quedan vacías.
- En lavado en seco se guardan `categoria` y una `cantidad` entera mayor que cero. `peso_kg` queda vacío.
- Cada orden comienza como `PENDIENTE`. El modelo Java controla la entrega y calcula el cobro.
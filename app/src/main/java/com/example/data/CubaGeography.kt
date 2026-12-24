package com.example.data

object CubaGeography {
    val provincesAndMunicipalities: Map<String, List<String>> = linkedMapOf(
        "Pinar del Río" to listOf(
            "Consolación del Sur", "Guane", "La Palma", "Los Palacios", "Mantua",
            "Minas de Matahambre", "Pinar del Río", "San Juan y Martínez",
            "San Luis", "Sandino", "Viñales"
        ),
        "Artemisa" to listOf(
            "Alquízar", "Artemisa", "Bahía Honda", "Bauta", "Caimito",
            "Candelaria", "Guanajay", "Güira de Melena", "Mariel",
            "San Antonio de los Baños", "San Cristóbal"
        ),
        "La Habana" to listOf(
            "Arroyo Naranjo", "Boyeros", "Centro Habana", "Cerro", "Cotorro",
            "Diez de Octubre", "Guanabacoa", "Habana del Este", "Habana Vieja",
            "La Lisa", "Marianao", "Playa", "Plaza de la Revolución",
            "Regla", "San Miguel del Padrón"
        ),
        "Mayabeque" to listOf(
            "Batabanó", "Bejucal", "Güines", "Jaruco", "Madruga",
            "Melena del Sur", "Nueva Paz", "Quivicán",
            "San José de las Lajas", "San Nicolás de Bari", "Santa Cruz del Norte"
        ),
        "Matanzas" to listOf(
            "Calimete", "Cárdenas", "Ciénaga de Zapata", "Colón",
            "Jagüey Grande", "Jovellanos", "Limonar", "Los Arabos",
            "Martí", "Matanzas", "Pedro Betancourt", "Perico", "Unión de Reyes"
        ),
        "Cienfuegos" to listOf(
            "Abreus", "Aguada de Pasajeros", "Cienfuegos", "Cruces",
            "Cumanayagua", "Lajas", "Palmira", "Rodas"
        ),
        "Villa Clara" to listOf(
            "Caibarién", "Camajuaní", "Cifuentes", "Corralillo",
            "Encrucijada", "Manicaragua", "Placetas", "Quemado de Güines",
            "Ranchuelo", "Remedios", "Sagua la Grande", "Santa Clara", "Santo Domingo"
        ),
        "Sancti Spíritus" to listOf(
            "Cabaiguán", "Fomento", "Jatibonico", "La Sierpe",
            "Sancti Spíritus", "Taguasco", "Trinidad", "Yaguajay"
        ),
        "Ciego de Ávila" to listOf(
            "Baraguá", "Bolivia", "Chambas", "Ciego de Ávila", "Ciro Redondo",
            "Florencia", "Majagua", "Morón", "Primero de Enero", "Venezuela"
        ),
        "Camagüey" to listOf(
            "Camagüey", "Carlos Manuel de Céspedes", "Esmeralda", "Florida",
            "Guáimaro", "Jimaguayú", "Minas", "Najasa", "Nuevitas",
            "Santa Cruz del Sur", "Sibanicú", "Sierra de Cubitas", "Vertientes"
        ),
        "Las Tunas" to listOf(
            "Amancio", "Colombia", "Jesús Menéndez", "Jobabo",
            "Las Tunas", "Majibacoa", "Manatí", "Puerto Padre"
        ),
        "Holguín" to listOf(
            "Antilla", "Báguanos", "Banes", "Cacocum", "Calixto García",
            "Cueto", "Frank País", "Gibara", "Holguín", "Mayarí",
            "Moa", "Rafael Freyre", "Sagua de Tánamo", "Urbano Noris"
        ),
        "Granma" to listOf(
            "Bartolomé Masó", "Bayamo", "Buey Arriba", "Campechuela",
            "Cauto Cristo", "Guisa", "Jiguaní", "Manzanillo",
            "Media Luna", "Niquero", "Pilón", "Río Cauto", "Yara"
        ),
        "Santiago de Cuba" to listOf(
            "Contramaestre", "Guamá", "Mella", "Palma Soriano",
            "San Luis", "Santiago de Cuba", "Segundo Frente",
            "Songo-La Maya", "Tercer Frente"
        ),
        "Guantánamo" to listOf(
            "Baracoa", "Caimanera", "El Salvador", "Guantánamo", "Imías",
            "Maisí", "Manuel Tames", "Niceto Pérez",
            "San Antonio del Sur", "Yateras"
        ),
        "Isla de la Juventud" to listOf(
            "Isla de la Juventud"
        )
    )

    val provinces: List<String> = provincesAndMunicipalities.keys.toList()

    fun municipalitiesFor(province: String): List<String> =
        provincesAndMunicipalities[province].orEmpty()

    fun provinceSlug(province: String): String {
        val normalized = java.text.Normalizer.normalize(province.trim(), java.text.Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase(java.util.Locale.ROOT)
            .replace("[^a-z0-9]+".toRegex(), "_")
            .trim('_')
        return normalized.ifBlank { "sin_provincia" }
    }

    fun sameProvince(a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        return provinceSlug(a) == provinceSlug(b)
    }
}

object AppCategories {
    val businessCategories: List<String> = listOf(
        "Comercio de venta de alimentos",
        "Restaurante, cafetería, pizzería",
        "Almacén o depósito",
        "Trabajos de Construcción",
        "Jardinería",
        "Carpintería",
        "Trabajos de Electricista",
        "Cocinero, repostería",
        "Salón de eventos",
        "Salón de belleza",
        "Otro"
    )

    val productCategories: List<String> = listOf(
        "Alimentos",
        "Medicina",
        "Aseo personal",
        "Cosméticos y perfumes",
        "Herramientas",
        "Ropa y calzados",
        "Útiles del hogar",
        "Materiales de construcción",
        "Materiales de electricidad",
        "Materiales de jardinería",
        "Otros"
    )

    val measureUnits: List<String> = listOf(
        "Gramos",
        "Onzas",
        "Libras",
        "Kilogramos",
        "Mililitros",
        "Centímetros"
    )
}

package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.BusinessEntity
import com.example.data.local.FollowedBusinessEntity
import com.example.data.local.JobOfferEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ProductReviewEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Populates realistic example businesses, store products, job offers, and reviews
 * in the user's selected province so the marketplace and global store can be previewed.
 * All demo IDs use a deterministic "demo_" prefix and never modify real or own businesses.
 */
object DemoCatalogSeeder {
    private val seedMutex = Mutex()

    private const val BIZ_GROCERY = "demo_biz_mercado_sol"
    private const val BIZ_PIZZA = "demo_biz_pizzeria_brisa"
    private const val BIZ_TOOLS = "demo_biz_ferreteria_roble"
    private const val BIZ_BEAUTY = "demo_biz_salon_palma"

    private const val DEMO_LINKS_PREFIX = "dto://demo/"

    suspend fun ensureSeededForProvince(
        context: Context,
        db: AppDatabase,
        rawProvince: String
    ) = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            val province = rawProvince.trim().ifBlank { CubaGeography.provinces.first() }
            val municipalities = CubaGeography.municipalitiesFor(province)
            val munPrimary = municipalities.firstOrNull().orEmpty().ifBlank { province }
            val munSecondary = municipalities.getOrNull(1) ?: munPrimary
            val munThird = municipalities.getOrNull(2) ?: munPrimary

            val businessDao = db.businessDao()
            val offerDao = db.jobOfferDao()
            val productDao = db.productDao()
            val reviewDao = db.productReviewDao()
            val followedDao = db.followedBusinessDao()

            val existingGrocery = businessDao.getBusinessById(BIZ_GROCERY)
            if (existingGrocery != null && CubaGeography.sameProvince(existingGrocery.province, province)) {
                return@withLock
            }

            val groceryImg = ensureSampleImageFile(context, "sample_grocery.jpg", R.drawable.img_sample_grocery_1798311760697)
            val pizzaImg = ensureSampleImageFile(context, "sample_pizza.jpg", R.drawable.img_sample_pizza_1798311762061)
            val toolsImg = ensureSampleImageFile(context, "sample_tools.jpg", R.drawable.img_sample_tools_1798311761995)
            val beautyImg = ensureSampleImageFile(context, "sample_beauty.jpg", R.drawable.img_sample_beauty_1798311762046)

            val now = System.currentTimeMillis()
            val hour = 3_600_000L

            val businesses = listOf(
                BusinessEntity(
                    id = BIZ_GROCERY,
                    isOwnBusiness = false,
                    name = "Mercado El Sol",
                    province = province,
                    municipality = munPrimary,
                    address = "Calle Martí #118 e/ Maceo y Céspedes",
                    latitude = null,
                    longitude = null,
                    phone = "+53 52841920",
                    category = "Comercio de venta de alimentos",
                    description = "Mercado familiar con combos de alimentos frescos, víveres secos y entrega a domicilio.",
                    imagePath = groceryImg,
                    connectionLink = "${DEMO_LINKS_PREFIX}mercado_sol",
                    updatedAt = now - hour * 2
                ),
                BusinessEntity(
                    id = BIZ_PIZZA,
                    isOwnBusiness = false,
                    name = "Pizzería La Brisa",
                    province = province,
                    municipality = munSecondary,
                    address = "Ave. Independencia #42 esq. Colón",
                    latitude = null,
                    longitude = null,
                    phone = "+53 54718293",
                    category = "Restaurante, cafetería, pizzería",
                    description = "Pizzas artesanales al horno, jugos tropicales naturales y merienda rápida en ambiente climatizado.",
                    imagePath = pizzaImg,
                    connectionLink = "${DEMO_LINKS_PREFIX}pizzeria_brisa",
                    updatedAt = now - hour * 3
                ),
                BusinessEntity(
                    id = BIZ_TOOLS,
                    isOwnBusiness = false,
                    name = "Ferretería El Roble",
                    province = province,
                    municipality = munThird,
                    address = "Carretera Central Km 2 #74",
                    latitude = null,
                    longitude = null,
                    phone = "+53 56104478",
                    category = "Trabajos de Construcción",
                    description = "Venta de herramientas, insumos eléctricos y servicios profesionales de reparación y construcción.",
                    imagePath = toolsImg,
                    connectionLink = "${DEMO_LINKS_PREFIX}ferreteria_roble",
                    updatedAt = now - hour * 4
                ),
                BusinessEntity(
                    id = BIZ_BEAUTY,
                    isOwnBusiness = false,
                    name = "Salón Palma Real",
                    province = province,
                    municipality = munPrimary,
                    address = "Calle 23 #204 e/ M y N",
                    latitude = null,
                    longitude = null,
                    phone = "+53 58392014",
                    category = "Salón de belleza",
                    description = "Estética integral, cuidado capilar profesional, keratina, manicure y productos cosméticos.",
                    imagePath = beautyImg,
                    connectionLink = "${DEMO_LINKS_PREFIX}salon_palma",
                    updatedAt = now - hour * 5
                )
            )

            businesses.forEach { businessDao.upsertBusiness(it) }

            val offers = listOf(
                JobOfferEntity(
                    id = "demo_offer_mercado_1",
                    businessId = BIZ_GROCERY,
                    businessName = "Mercado El Sol",
                    businessCategory = "Comercio de venta de alimentos",
                    title = "Dependiente de Mercado",
                    description = "Atención a clientes, organización de mercancía y caja. Turno rotativo diurno con salario base más estímulo.",
                    address = "Calle Martí #118 e/ Maceo y Céspedes, $munPrimary",
                    latitude = null,
                    longitude = null,
                    phone = "+53 52841920",
                    createdAt = now - hour * 4
                ),
                JobOfferEntity(
                    id = "demo_offer_pizza_1",
                    businessId = BIZ_PIZZA,
                    businessName = "Pizzería La Brisa",
                    businessCategory = "Restaurante, cafetería, pizzería",
                    title = "Pizzero / Ayudante de Cocina",
                    description = "Buscamos persona responsable con experiencia básica en preparación de masas y salsas. Horario de tarde-noche.",
                    address = "Ave. Independencia #42 esq. Colón, $munSecondary",
                    latitude = null,
                    longitude = null,
                    phone = "+53 54718293",
                    createdAt = now - hour * 6
                ),
                JobOfferEntity(
                    id = "demo_offer_roble_1",
                    businessId = BIZ_TOOLS,
                    businessName = "Ferretería El Roble",
                    businessCategory = "Trabajos de Construcción",
                    title = "Electricista y Albañil con Experiencia",
                    description = "Incorporación inmediata para obra residencial. Pago semanal garantizado y transporte incluido.",
                    address = "Carretera Central Km 2 #74, $munThird",
                    latitude = null,
                    longitude = null,
                    phone = "+53 56104478",
                    createdAt = now - hour * 8
                ),
                JobOfferEntity(
                    id = "demo_offer_palma_1",
                    businessId = BIZ_BEAUTY,
                    businessName = "Salón Palma Real",
                    businessCategory = "Salón de belleza",
                    title = "Estilista / Manicurista",
                    description = "Puesto disponible en cabina moderna con clientela fija y pago por comisión competitiva.",
                    address = "Calle 23 #204 e/ M y N, $munPrimary",
                    latitude = null,
                    longitude = null,
                    phone = "+53 58392014",
                    createdAt = now - hour * 10
                )
            )
            offers.forEach { offerDao.upsertOffer(it) }

            val products = listOf(
                ProductEntity(
                    id = "demo_prod_grocery_1",
                    businessId = BIZ_GROCERY,
                    businessName = "Mercado El Sol",
                    businessAddress = "Calle Martí #118 e/ Maceo y Céspedes, $munPrimary",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 52841920",
                    title = "Combo Familiar Premium",
                    description = "Incluye 2 kg de arroz blanco grano largo, 1 kg de frijoles negros, botella de aceite dorado, pasta artesanal, cartón de huevos frescos, ajo y pimientos.",
                    priceText = "2 850 CUP",
                    category = "Alimentos",
                    otherCategoryDetail = "",
                    measureUnit = "Kilogramos",
                    measureValue = "5",
                    imagePathsJoined = groceryImg.orEmpty(),
                    ratingSum = 10,
                    ratingCount = 2,
                    averageRating = 5.0f,
                    createdAt = now - hour * 2,
                    updatedAt = now - hour * 2
                ),
                ProductEntity(
                    id = "demo_prod_grocery_2",
                    businessId = BIZ_GROCERY,
                    businessName = "Mercado El Sol",
                    businessAddress = "Calle Martí #118 e/ Maceo y Céspedes, $munPrimary",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 52841920",
                    title = "Cesta de Víveres Esenciales",
                    description = "Selección práctica de granos, aceite vegetal y vegetales frescos del día listos para recoger o recibir a domicilio.",
                    priceText = "1 650 CUP",
                    category = "Alimentos",
                    otherCategoryDetail = "",
                    measureUnit = "Kilogramos",
                    measureValue = "3",
                    imagePathsJoined = groceryImg.orEmpty(),
                    ratingSum = 5,
                    ratingCount = 1,
                    averageRating = 5.0f,
                    createdAt = now - hour * 5,
                    updatedAt = now - hour * 5
                ),
                ProductEntity(
                    id = "demo_prod_pizza_1",
                    businessId = BIZ_PIZZA,
                    businessName = "Pizzería La Brisa",
                    businessAddress = "Ave. Independencia #42 esq. Colón, $munSecondary",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 54718293",
                    title = "Pizza Jamón y Queso + 2 Jugos",
                    description = "Masa artesanal horneada al momento con queso fundido, jamón, albahaca fresca y dos vasos grandes de jugo frío de mango natural.",
                    priceText = "1 900 CUP",
                    category = "Alimentos",
                    otherCategoryDetail = "",
                    measureUnit = "Gramos",
                    measureValue = "450",
                    imagePathsJoined = pizzaImg.orEmpty(),
                    ratingSum = 10,
                    ratingCount = 2,
                    averageRating = 5.0f,
                    createdAt = now - hour * 3,
                    updatedAt = now - hour * 3
                ),
                ProductEntity(
                    id = "demo_prod_pizza_2",
                    businessId = BIZ_PIZZA,
                    businessName = "Pizzería La Brisa",
                    businessAddress = "Ave. Independencia #42 esq. Colón, $munSecondary",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 54718293",
                    title = "Combo Merienda Especial",
                    description = "Porción doble de pizza napolitana recién horneada acompañada de jugo natural frío de estación.",
                    priceText = "980 CUP",
                    category = "Alimentos",
                    otherCategoryDetail = "",
                    measureUnit = "Mililitros",
                    measureValue = "350",
                    imagePathsJoined = pizzaImg.orEmpty(),
                    ratingSum = 4,
                    ratingCount = 1,
                    averageRating = 4.0f,
                    createdAt = now - hour * 7,
                    updatedAt = now - hour * 7
                ),
                ProductEntity(
                    id = "demo_prod_tools_1",
                    businessId = BIZ_TOOLS,
                    businessName = "Ferretería El Roble",
                    businessAddress = "Carretera Central Km 2 #74, $munThird",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 56104478",
                    title = "Kit Taladro Inalámbrico + Nivel",
                    description = "Taladro percutor 20V con set de brocas, nivel de aluminio, cinta métrica de 8m, juego de destornilladores y guantes de seguridad.",
                    priceText = "14 500 CUP",
                    category = "Herramientas",
                    otherCategoryDetail = "",
                    measureUnit = "Kilogramos",
                    measureValue = "2.5",
                    imagePathsJoined = toolsImg.orEmpty(),
                    ratingSum = 5,
                    ratingCount = 1,
                    averageRating = 5.0f,
                    createdAt = now - hour * 4,
                    updatedAt = now - hour * 4
                ),
                ProductEntity(
                    id = "demo_prod_tools_2",
                    businessId = BIZ_TOOLS,
                    businessName = "Ferretería El Roble",
                    businessAddress = "Carretera Central Km 2 #74, $munThird",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 56104478",
                    title = "Rollo Cable Eléctrico Reforzado",
                    description = "Conductor de cobre aislado ideal para instalaciones eléctricas residenciales y talleres.",
                    priceText = "5 200 CUP",
                    category = "Materiales de electricidad",
                    otherCategoryDetail = "",
                    measureUnit = "Centímetros",
                    measureValue = "2500",
                    imagePathsJoined = toolsImg.orEmpty(),
                    ratingSum = 4,
                    ratingCount = 1,
                    averageRating = 4.0f,
                    createdAt = now - hour * 9,
                    updatedAt = now - hour * 9
                ),
                ProductEntity(
                    id = "demo_prod_beauty_1",
                    businessId = BIZ_BEAUTY,
                    businessName = "Salón Palma Real",
                    businessAddress = "Calle 23 #204 e/ M y N, $munPrimary",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 58392014",
                    title = "Kit Capilar Nourish & Repair",
                    description = "Champú nutritivo y acondicionador reparador con extractos botánicos y cepillo de madera natural.",
                    priceText = "4 800 CUP",
                    category = "Cosméticos y perfumes",
                    otherCategoryDetail = "",
                    measureUnit = "Mililitros",
                    measureValue = "400",
                    imagePathsJoined = beautyImg.orEmpty(),
                    ratingSum = 10,
                    ratingCount = 2,
                    averageRating = 5.0f,
                    createdAt = now - hour * 6,
                    updatedAt = now - hour * 6
                ),
                ProductEntity(
                    id = "demo_prod_beauty_2",
                    businessId = BIZ_BEAUTY,
                    businessName = "Salón Palma Real",
                    businessAddress = "Calle 23 #204 e/ M y N, $munPrimary",
                    businessLatitude = null,
                    businessLongitude = null,
                    businessPhone = "+53 58392014",
                    title = "Trío de Sérums Botánicos",
                    description = "Aceite botánico facial, sérum iluminador y esencia restauradora para hidratación profunda diaria.",
                    priceText = "3 600 CUP",
                    category = "Aseo personal",
                    otherCategoryDetail = "",
                    measureUnit = "Mililitros",
                    measureValue = "90",
                    imagePathsJoined = beautyImg.orEmpty(),
                    ratingSum = 5,
                    ratingCount = 1,
                    averageRating = 5.0f,
                    createdAt = now - hour * 11,
                    updatedAt = now - hour * 11
                )
            )
            products.forEach { productDao.upsertProduct(it) }

            val reviews = listOf(
                ProductReviewEntity(
                    id = "demo_rev_1",
                    productId = "demo_prod_grocery_1",
                    businessId = BIZ_GROCERY,
                    authorName = "Yanet Morales",
                    rating = 5,
                    comment = "Todo llegó súper fresco y bien embalado. Muy recomendable.",
                    createdAt = now - hour * 2
                ),
                ProductReviewEntity(
                    id = "demo_rev_2",
                    productId = "demo_prod_grocery_1",
                    businessId = BIZ_GROCERY,
                    authorName = "Luis Herrera",
                    rating = 5,
                    comment = "Excelente relación calidad-precio y atención rápida.",
                    createdAt = now - hour * 4
                ),
                ProductReviewEntity(
                    id = "demo_rev_3",
                    productId = "demo_prod_pizza_1",
                    businessId = BIZ_PIZZA,
                    authorName = "Claudia Díaz",
                    rating = 5,
                    comment = "La masa crujiente y el jugo de mango frío estaban espectaculares.",
                    createdAt = now - hour * 3
                ),
                ProductReviewEntity(
                    id = "demo_rev_4",
                    productId = "demo_prod_pizza_1",
                    businessId = BIZ_PIZZA,
                    authorName = "Marcos Vega",
                    rating = 5,
                    comment = "Muy buena porción y llegó caliente.",
                    createdAt = now - hour * 5
                ),
                ProductReviewEntity(
                    id = "demo_rev_5",
                    productId = "demo_prod_tools_1",
                    businessId = BIZ_TOOLS,
                    authorName = "Javier Pérez",
                    rating = 5,
                    comment = "Herramientas resistentes y originales. Excelente servicio.",
                    createdAt = now - hour * 6
                ),
                ProductReviewEntity(
                    id = "demo_rev_6",
                    productId = "demo_prod_beauty_1",
                    businessId = BIZ_BEAUTY,
                    authorName = "Aylin Torres",
                    rating = 5,
                    comment = "Deja el cabello suave desde la primera aplicación.",
                    createdAt = now - hour * 5
                ),
                ProductReviewEntity(
                    id = "demo_rev_7",
                    productId = "demo_prod_beauty_1",
                    businessId = BIZ_BEAUTY,
                    authorName = "Sandra Gómez",
                    rating = 5,
                    comment = "Aroma riquísimo y muy buena presentación.",
                    createdAt = now - hour * 8
                )
            )
            reviews.forEach { reviewDao.insertReview(it) }

            // Auto-follow 2 example businesses only if user has no followed businesses yet,
            // so "En tienda" is immediately vibrant while leaving 2 unfollowed for testing.
            if (followedDao.getFollowedBusinessIds().isEmpty()) {
                followedDao.followAll(
                    listOf(
                        FollowedBusinessEntity(
                            businessId = BIZ_GROCERY,
                            businessName = "Mercado El Sol",
                            connectionLink = "${DEMO_LINKS_PREFIX}mercado_sol",
                            followedAt = now - hour
                        ),
                        FollowedBusinessEntity(
                            businessId = BIZ_PIZZA,
                            businessName = "Pizzería La Brisa",
                            connectionLink = "${DEMO_LINKS_PREFIX}pizzeria_brisa",
                            followedAt = now - hour * 2
                        )
                    )
                )
            }
        }
    }

    private fun ensureSampleImageFile(context: Context, fileName: String, resId: Int): String? {
        return try {
            val dir = File(context.filesDir, "sample_media")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            if (outFile.exists() && outFile.length() > 0L) {
                return outFile.absolutePath
            }
            val bitmap = BitmapFactory.decodeResource(context.resources, resId) ?: return null
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}

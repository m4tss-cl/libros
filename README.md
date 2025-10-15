# Catálogo de Libros - Android App

Aplicación Android para gestionar un catálogo de libros con autenticación de usuarios.

## Arquitectura

**La aplicación sigue el mismo patrón que XanoStoreKotlin:**
- ✅ **Sin ViewModels** - Toda la lógica en Activities y Fragments
- ✅ **TokenManager** - Gestión centralizada del token de autenticación
- ✅ **Coroutines con lifecycleScope** - Para llamadas asíncronas
- ✅ **ViewBinding** en todas las Activities y Fragments
- ✅ **HomeActivity con Fragments** - Navegación con Bottom Navigation

## Características

- ✅ **Autenticación de usuarios** (Login/Signup)
- ✅ **Catálogo de libros** con búsqueda en tiempo real
- ✅ **Agregar nuevos libros** con múltiples imágenes
- ✅ **Detalle de libros** con slider de imágenes
- ✅ **Perfil de usuario**
- ✅ **Bottom Navigation** para navegación entre secciones

### Estructura de paquetes

```
com.example.libros/
├── data/
│   ├── api/
│   │   ├── ApiConfig.kt
│   │   ├── AuthInterceptor.kt
│   │   ├── AuthService.kt
│   │   ├── BookService.kt
│   │   ├── RetrofitClient.kt
│   │   ├── TokenManager.kt ✨ (como XanoStoreKotlin)
│   │   └── UploadService.kt
│   └── model/
│       ├── AuthResponse.kt
│       ├── Book.kt
│       ├── CreateBookRequest.kt
│       ├── CreateBookResponse.kt
│       ├── LoginRequest.kt
│       ├── SignupRequest.kt
│       └── User.kt
├── ui/
│   ├── activity/
│   │   ├── AddBookActivity.kt
│   │   ├── BookDetailActivity.kt
│   │   ├── HomeActivity.kt ✨ (como XanoStoreKotlin)
│   │   ├── LoginActivity.kt
│   │   └── SignupActivity.kt
│   ├── adapter/
│   │   ├── BookAdapter.kt
│   │   └── ImageSliderAdapter.kt
│   └── fragment/
│       ├── BooksFragment.kt ✨ (sin ViewModel)
│       └── ProfileFragment.kt ✨ (sin ViewModel)
```

## Diferencias clave con la versión anterior

### ❌ ELIMINADO:
- ViewModels (AuthViewModel, BookViewModel)
- ViewModelFactory
- Repositories (AuthRepository, BookRepository, UploadRepository)

### ✅ AGREGADO:
- **TokenManager** - Maneja el token como en XanoStoreKotlin
- **HomeActivity** - Activity principal con Bottom Navigation
- **Lógica directa en Activities/Fragments** - Usando lifecycleScope

## Cómo funciona (igual que XanoStoreKotlin)

### LoginActivity
```kotlin
private fun login(email: String, password: String) {
    lifecycleScope.launch {
        val response = authService.login(LoginRequest(email, password))
        if (response.isSuccessful) {
            tokenManager.saveToken(response.body()!!.authToken)
            navigateToHome()
        }
    }
}
```

### BooksFragment
```kotlin
private fun loadBooks() {
    lifecycleScope.launch {
        val response = bookService.getAllBooks()
        if (response.isSuccessful) {
            allBooks = response.body()!!
            bookAdapter.submitList(allBooks)
        }
    }
}
```

### AddBookActivity
```kotlin
// Subida de imágenes igual que XanoStoreKotlin
private fun uploadImages() {
    lifecycleScope.launch {
        selectedImageUris.forEach { uri ->
            val response = uploadService.uploadImage(body)
            if (response.isSuccessful) {
                uploadedImages.add(response.body()!!)
            }
        }
    }
}
```

## API Endpoints

### Autenticación (BASE_AUTH)
- `POST /auth/login` - Iniciar sesión
- `POST /auth/signup` - Registrar nuevo usuario
- `GET /auth/me` - Obtener información del usuario actual

### Productos/Libros (STORE_BASE)
- `GET /product` - Obtener todos los libros
- `GET /product/{id}` - Obtener un libro específico
- `POST /product` - Crear nuevo libro
- `PATCH /product/{id}` - Actualizar libro
- `DELETE /product/{id}` - Eliminar libro
- `POST /upload/image` - Subir imagen

## Flujo de la Aplicación

1. **LoginActivity** → El usuario inicia sesión o va a SignupActivity
2. **HomeActivity** → Pantalla principal con Bottom Navigation
3. **BooksFragment** → Lista de libros con búsqueda y FAB para agregar
4. **AddBookActivity** → Formulario para crear libros con múltiples imágenes
5. **BookDetailActivity** → Información completa del libro con slider de imágenes
6. **ProfileFragment** → Información del usuario con opción de cerrar sesión

## Proceso de Subida de Imágenes

**Exactamente igual que XanoStoreKotlin:**

1. El usuario selecciona una o más imágenes
2. Cada imagen se sube individualmente a `/upload/image`
3. La API devuelve los datos de la imagen (path, name, type, size, mime, meta)
4. Estos datos se agregan a la lista `uploadedImages`
5. Al crear el libro, se envía el array completo en el campo `imagenes`

## TokenManager

```kotlin
class TokenManager(context: Context) {
    fun saveToken(token: String)
    fun getToken(): String?
    fun clearToken()
    fun isLoggedIn(): Boolean
}
```

Usado en:
- **AuthInterceptor** - Agrega el token a todas las requests
- **LoginActivity/SignupActivity** - Guarda el token después de autenticación
- **ProfileFragment** - Limpia el token al cerrar sesión

## Dependencias Principales

- **Retrofit 2.9.0**: Para llamadas a la API
- **Gson**: Serialización/deserialización JSON
- **OkHttp Logging Interceptor**: Para debugging de requests
- **Coroutines**: Programación asíncrona
- **Lifecycle Components**: lifecycleScope para coroutines
- **Glide 4.16.0**: Carga de imágenes
- **ViewPager2**: Para slider de imágenes
- **Material Components**: UI moderna

## Características de Seguridad

- Token de autenticación guardado en SharedPreferences via TokenManager
- AuthInterceptor agrega el token automáticamente a todas las peticiones
- Verificación de sesión al iniciar LoginActivity
- Cierre de sesión limpia el token

## Notas Importantes

1. **Sin ViewModels** - Igual que XanoStoreKotlin, toda la lógica está en Activities/Fragments
2. **lifecycleScope** - Se usa para las coroutines en lugar de viewModelScope
3. Las imágenes se suben individualmente antes de crear el libro
4. El token se mantiene hasta que el usuario cierre sesión
5. La búsqueda es local y filtra los libros ya cargados

## Próximas Mejoras Posibles

- [ ] Paginación en el catálogo
- [ ] Caché de imágenes offline
- [ ] Edición de libros existentes
- [ ] Filtros avanzados por categoría y precio
- [ ] Favoritos de usuario
- [ ] Compartir libros

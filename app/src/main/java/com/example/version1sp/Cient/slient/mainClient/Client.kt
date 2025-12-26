//package mainClient
//import io.ktor.client.*
//import io.ktor.client.call.body
//import io.ktor.client.engine.*
//import io.ktor.client.engine.android.Android
//import io.ktor.client.plugins.DefaultRequest
//import io.ktor.client.plugins.HttpTimeout
//import io.ktor.client.plugins.contentnegotiation.*
//import io.ktor.client.plugins.logging.*
//import io.ktor.client.request.get
//import io.ktor.client.request.post
//import io.ktor.client.request.setBody
//import io.ktor.client.statement.HttpResponse
//import io.ktor.client.utils.EmptyContent.contentType
//import io.ktor.http.ContentType
//import io.ktor.http.HttpStatusCode
//import io.ktor.http.URLProtocol
//import io.ktor.serialization.kotlinx.json.*
//import kotlinx.serialization.json.Json
//import model.FirstTimeUserLoginRequest
//import io.ktor.http.contentType
//import kotlinx.coroutines.runBlocking
//import model.Group
//import model.GroupActivityModel
//import model.GroupActivityRequest
//import model.GroupActivityThroughGroupRequest
//import model.GroupActivityWhilePaymentRequest
//import model.TransactionModel
//import model.groupModel
//import model.loginUserResponse
//import model.userModel
//
//val client = HttpClient(Android) {
//
//    install(ContentNegotiation) {
//        json(Json {
//            prettyPrint = true
//            isLenient = true
//            ignoreUnknownKeys = true
//        })
//    }
//    install(HttpTimeout) {
//        socketTimeoutMillis = 3000
//        requestTimeoutMillis = 3000
//        connectTimeoutMillis = 3000
//    }
//
//    install(DefaultRequest) {
//        url {
//            host = "localhost"
//            port = 8085
//            protocol = URLProtocol.HTTP
//        }
//    }
//
//    install(Logging) {
//        logger = Logger.DEFAULT
//        level = LogLevel.ALL
//    }
//}
//
//suspend fun createNewUser(body: FirstTimeUserLoginRequest): userModel? {
//    val response: HttpResponse = client.post("/users/signup") {
//        contentType(ContentType.Application.Json)
//        setBody(body)
//    }
//
//    return when (response.status) {
//        HttpStatusCode.Created -> {
//            println("User created successfully on the server.")
//            response.body<userModel>()
//        }
//        HttpStatusCode.Gone -> {
//            println("Server responded: This user already exists.")
//            null
//        }
//        else -> {
//            println("An unexpected error occurred: ${response.status}")
//            null
//        }
//    }
//}
//
//suspend fun loginUser(body: FirstTimeUserLoginRequest): loginUserResponse? {
//    val response: HttpResponse = client.get("/users/login")
//    return when (response.status) {
//        HttpStatusCode.OK -> {
//            println("User logged in.")
//            response.body<loginUserResponse>()
//        }
//        else -> {
//            println("An unexpected error occurred: ${response.status}")
//            null
//        }
//    }
//}
//
////function for group controller
//
//suspend fun createGroup(body: Group,admin:String,memberList: List<String>): groupModel? {
//    val response: HttpResponse = client.post("/groups/{${admin}}/newgroup}") {
//        contentType(ContentType.Application.Json)
//        setBody(body)
//    }
//    return when (response.status) {
//        HttpStatusCode.Created -> {
//            println("Group created successfully on the server.")
//            response.body<groupModel>()
//        }
//    else -> {
//        println("An unexpected error occurred or group is already existed: ${response.status}")
//        null
//        }
//    }
//}
//
////function for groupActivitys Controller
//
//suspend fun addTransactionAfterPayment(
//    userId: String,
//    transactionId: String,
//    requestBody: GroupActivityRequest
//): GroupActivityModel {
//    println("Calling addTransactionAfterPayment...")
//    return client.post("$userId/$transactionId/transactonation") {
//        contentType(ContentType.Application.Json)
//        setBody(requestBody)
//    }.body()
//}
//
//
//suspend fun addTransactionWhilePaying(
//    requestBody: GroupActivityWhilePaymentRequest
//): TransactionModel {
//    println(" Calling addTransactionWhilePaying...")
//    return client.post("transactonationWhilePaying") {
//        contentType(ContentType.Application.Json)
//        setBody(requestBody)
//    }.body()
//}
//
//
//suspend fun addTransactionThroughGroup(
//    groupId: String,
//    requestBody: GroupActivityThroughGroupRequest
//): TransactionModel {
//    println("Calling addTransactionThroughGroup...")
//    return client.post("$groupId/transactonationThroughtGroup") {
//        contentType(ContentType.Application.Json)
//        setBody(requestBody)
//    }.body()
//}
//
////demo kaliya hai seriously mat lana
////if seriusly liya to apne risk paa
//
//fun main(): Unit = runBlocking {
//    val body = FirstTimeUserLoginRequest(
//        userName = "utkarsh",
//        email = "pce2023itkumar026@poornima.org",
//        password = "udaipur"
//    )
//
//    try {
//        val newUser = createNewUser(body)
//        if (newUser != null) {
//            println("SUCCESS: $newUser")
//        } else {
//            println("CLIENT INFO: Could not create user. They may already exist.")
//        }
//    } catch (e: Exception) {
//        println("A critical error occurred: ${e.message}")
//        e.printStackTrace()
//    }
//}

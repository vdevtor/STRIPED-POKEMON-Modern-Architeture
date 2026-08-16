package com.vitorthemyth.network.config

data class NetworkConfig(
    val baseUrl : String
){
    init {
        require(baseUrl.isNotBlank()) {
            "Base url must not be blank."
        }

        require(baseUrl.endsWith("/")){
            "Base url must end with '/'."
        }
    }
}

//makes easier to testing, able to define different url for our unit test,
//use of mockwebservices and api changes without changing the builder so trading retrofit for ktor for instance

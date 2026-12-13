
package com.example.certamen.hackatime.domain


internal fun fixture(name: String) : String =
    checkNotNull(
        // create anonymous object to use .javaClass
        object {}.javaClass.getResource("/${name}")
    ) {
        "missing fixture ${name}"
    }.readText()


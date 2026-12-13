
package com.example.certamen.hackatime


internal fun fixture(name: String) : String =
    checkNotNull(java.Class.getResource("/${name}")) {
        "missing fixture ${name}"
    }.readText()


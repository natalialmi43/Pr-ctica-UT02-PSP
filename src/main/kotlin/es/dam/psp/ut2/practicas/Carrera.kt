package es.dam.psp.ut2.practicas

import kotlin.random.Random
import kotlin.random.nextInt
import kotlin.random.nextLong

/**
 * Práctica 1 · Carrera de hilos. Código de partida: completa los TODO (sus letras son las de
 * los apartados del enunciado).
 *
 * Apuntes UT-2, apartados 2 (crear, esperar e interrumpir), 3 (estados) y 6.1 (synchronized).
 * Ejecutar: ▶ junto a `main`. Mientras falten los TODO, lanza NotImplementedError.
 *
 * Cada corredor es un hilo que avanza entre 1 y 10 metros cada 100-300 ms hasta llegar a 100 m.
 * La Meta registra el orden de llegada. Cuando han llegado 3 corredores (podio), el juez
 * interrumpe a los demás, que deben retirarse indicando cuántos metros llevaban.
 */

const val DISTANCIA = 100
const val PODIO = 3

class Meta {
    private val llegadas = mutableListOf<String>()

    fun llegar(nombre: String): Int {
        synchronized(this){
            llegadas.add(nombre)
            return llegados()
        }
    }

    fun llegados(): Int {
        synchronized(this){
            return llegadas.size
        }
    }

    fun clasificacion(): List<String> = synchronized(this) { llegadas.toList() }
}

class Corredor(nombre: String, private val meta: Meta) : Thread(nombre) {
    var metros = 0
        private set                 // solo el propio corredor cambia sus metros; el juez los lee

    override fun run() {
        try {
            while (metros< DISTANCIA && !Thread.currentThread().isInterrupted) {
                Thread.sleep(Random.nextLong(100, 301))
                metros += Random.nextInt(1, 11)
                if (metros > DISTANCIA || metros == DISTANCIA) {
                    metros = DISTANCIA
                }
            }
            if(metros == DISTANCIA) {
                println("$name llega en el puesto ${meta.llegar(name)}")
            }

        }catch (e: InterruptedException){
            println("${Thread.currentThread().name} se retira en $metros m")
        }

    }
}

fun main() {
    val meta = Meta()
    val corredores = listOf("Ana", "Bruno", "Carla", "David", "Elena", "Fran").map { Corredor(it, meta) }


    corredores.forEach { it.start() }


    while(meta.llegados() < PODIO){
        Thread.sleep(500)
        println(corredores.joinToString(" | ") { "${it.name}: ${it.metros}m (${it.state})" })


    }

    corredores.forEach { if(it.isAlive){it.interrupt()} }

    corredores.forEach { it.join() }

    println(meta.clasificacion())
}

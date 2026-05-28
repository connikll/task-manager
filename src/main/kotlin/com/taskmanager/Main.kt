package com.taskmanager

fun main() {
    val repository = TaskRepository()
    val menu = MenuController(repository)
    menu.start()
}
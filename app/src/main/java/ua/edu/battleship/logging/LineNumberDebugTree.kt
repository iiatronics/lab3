package ua.edu.battleship.logging

import timber.log.Timber

class LineNumberDebugTree : Timber.DebugTree() {
    override fun createStackElementTag(element: StackTraceElement): String =
        "${super.createStackElementTag(element)}:${element.lineNumber}"
}

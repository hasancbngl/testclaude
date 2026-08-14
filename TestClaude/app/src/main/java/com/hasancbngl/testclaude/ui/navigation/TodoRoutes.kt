package com.hasancbngl.testclaude.ui.navigation

import com.hasancbngl.testclaude.domain.NEW_TODO_ID

object TodoRoutes {

    const val ARG_TODO_ID = "todoId"

    const val LIST = "todo_list"

    /** Pattern registered with the nav graph; use [detail] to build an actual destination. */
    const val DETAIL = "todo_detail?$ARG_TODO_ID={$ARG_TODO_ID}"

    /** Omit [todoId] to open the details screen in "new to-do" mode. */
    fun detail(todoId: Long = NEW_TODO_ID): String = "todo_detail?$ARG_TODO_ID=$todoId"
}

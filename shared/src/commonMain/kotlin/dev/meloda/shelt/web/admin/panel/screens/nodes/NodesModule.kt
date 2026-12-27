package dev.meloda.shelt.web.admin.panel.screens.nodes

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val nodesModule = module {
    viewModelOf(::NodesViewModel)
}

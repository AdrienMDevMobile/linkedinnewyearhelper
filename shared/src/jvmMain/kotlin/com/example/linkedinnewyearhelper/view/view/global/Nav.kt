package com.example.linkedinnewyearhelper.view.view.global

import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.tab_connections
import linkedinnewyearhelper.shared.generated.resources.tab_templates

val NAV = listOf(
    Triple(Tab.TEMPLATES, Res.string.tab_templates, AppIcons.Edit),
    Triple(Tab.CONNECTIONS, Res.string.tab_connections, AppIcons.People),
)
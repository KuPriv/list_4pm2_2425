package com.example.list_4pm2_2425.app_view_models

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.list_4pm2_2425.data.Section
import com.example.list_4pm2_2425.repository.AppRepository

class SectionViewModel : ViewModel() {
    var sectionList: LiveData<List<Section>> = AppRepository.getInstance().listOfSection

    private var _section: Section? = null

    val section
        get()=_section

    init {
        AppRepository.getInstance().section.observeForever {
            _section=it
        }
    }

    fun deleteSection(){
        if(section!=null)
            AppRepository.getInstance().deleteSection(section!!)
    }

    fun appendSection(sectionName: String){
        val section=Section()
        section.name=sectionName
        AppRepository.getInstance().updateSection(section)
    }

    fun updateSection(sectionName: String){
        if (_section!=null){
            _section!!.name=sectionName
            AppRepository.getInstance().updateSection(_section!!)
        }
    }

    fun setCurrentSection(section: Section){
        AppRepository.getInstance().setCurrentSection(section)
    }
}
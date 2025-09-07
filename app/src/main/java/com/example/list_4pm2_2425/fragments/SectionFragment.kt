package com.example.list_4pm2_2425.fragments

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.list_4pm2_2425.MainActivity
import com.example.list_4pm2_2425.R
import com.example.list_4pm2_2425.app_view_models.SectionViewModel
import com.example.list_4pm2_2425.data.Section
import com.example.list_4pm2_2425.data.NamesOfFragment
import com.example.list_4pm2_2425.databinding.FragmentSectionBinding
import com.example.list_4pm2_2425.interfaces.ActivityCallbacks

class SectionFragment : Fragment(), MainActivity.Edit {

    companion object {
        private var INSTANCE: SectionFragment? = null
        fun getInstance(): SectionFragment {
            if (INSTANCE == null) INSTANCE = SectionFragment()
            return INSTANCE ?: throw Exception("SectionFragment не создан")
        }
    }

    private lateinit var viewModel: SectionViewModel
    private lateinit var _binding: FragmentSectionBinding
    val binding
        get()=_binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSectionBinding.inflate(inflater, container, false)
        binding.rvSection.layoutManager=
            LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(SectionViewModel::class.java)
        activityCallbacks?.newTitle("Список секций")
        viewModel.sectionList.observe(viewLifecycleOwner){
            binding.rvSection.adapter=SectionAdapter(it?:emptyList())
        }
    }

    private inner class SectionAdapter(private val items: List<Section>)
        : RecyclerView.Adapter<SectionAdapter.ItemHolder>() {

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): SectionAdapter.ItemHolder{
            val view = layoutInflater.inflate(R.layout.element_section_list, parent, false)
            return ItemHolder(view)
        }
        override fun getItemCount(): Int = items.size
        override fun onBindViewHolder(holder: SectionAdapter.ItemHolder, position: Int) {
            holder.bind(items[position])
        }

        private var lastView: View? = null
        private fun updateCurrentView(view: View){
            lastView?.findViewById<ConstraintLayout>(R.id.clSection)?.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.white)
            )
            lastView?.findViewById<TextView>(R.id.tvSection)?.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.black)
            )
            view.findViewById<ConstraintLayout>(R.id.clSection)?.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.myBlue)
            )
            view.findViewById<TextView>(R.id.tvSection)?.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.white)
            )
            lastView=view
        }

        private inner class ItemHolder(view: View)
            : RecyclerView.ViewHolder(view) {
                private lateinit var section : Section

                fun bind(section : Section) {
                    this.section=section
                    val tv = itemView.findViewById<TextView>(R.id.tvSection)
                    tv.text=section.name


                    val cl = View.OnClickListener {
                        viewModel.setCurrentSection(section)
                        updateCurrentView(itemView)
                    }

                    val icl=itemView.findViewById<ConstraintLayout>(R.id.clSection)
                    icl.setOnClickListener(cl)
                    icl.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), R.color.white))

                    if (section==viewModel.section)
                        updateCurrentView(itemView)

                    icl.setOnLongClickListener {
                        icl.callOnClick()
                        activityCallbacks?.showFragment(NamesOfFragment.GROUP)
                        true
                    }

                }
            }
        }

    override fun append() {
        editSection()
    }

    override fun update() {
        editSection(viewModel.section?.name ?: "")
    }

    override fun delete() {
        deleteDialog()
    }

    private fun deleteDialog(){
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление!")
            .setMessage("Вы действительно хотите удалить секцию ${viewModel.section?.name ?: ""}?")
            .setPositiveButton("ДА") {_, _ ->
                viewModel.deleteSection()
            }
            .setNegativeButton("НЕТ", null)
            .setCancelable(true)
            .create()
            .show()
    }

    private fun editSection(sectionName: String=""){
        val mDialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_string, null)
        val messageText = mDialogView.findViewById<TextView>(R.id.tvInfo)
        val inputString = mDialogView.findViewById<EditText>(R.id.etString)
        inputString.setText(sectionName)
        messageText.text="Укажите наименование секции"

        AlertDialog.Builder(requireContext())
            .setTitle("ИЗМЕНЕНИЕ ДАННЫХ")
            .setView(mDialogView)
            .setPositiveButton("подтверждаю") {_, _ ->
                Log.d("Info", inputString.text.toString())
                if (inputString.text.isNotBlank()){
                    if (sectionName.isBlank())
                        viewModel.appendSection(inputString.text.toString())
                    else
                        viewModel.updateSection(inputString.text.toString())
                }
            }
            .setNegativeButton("отмена", null)
            .setCancelable(true)
            .create()
            .show()
    }

    private var activityCallbacks : ActivityCallbacks? = null
    override fun onAttach(context: Context) {
        activityCallbacks = context as ActivityCallbacks
        super.onAttach(context)
    }
}
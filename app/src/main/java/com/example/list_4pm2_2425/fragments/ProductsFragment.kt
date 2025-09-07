package com.example.list_4pm2_2425.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.list_4pm2_2425.MainActivity
import com.example.list_4pm2_2425.R
import com.example.list_4pm2_2425.app_view_models.ProductsViewModel
import com.example.list_4pm2_2425.data.Group
import com.example.list_4pm2_2425.data.NamesOfFragment
import com.example.list_4pm2_2425.data.Product
import com.example.list_4pm2_2425.databinding.FragmentProductsBinding
import com.example.list_4pm2_2425.interfaces.ActivityCallbacks
import com.example.list_4pm2_2425.repository.AppRepository
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProductsFragment : Fragment() {

    companion object {
        private lateinit var group: Group
        fun newInstance(group: Group): ProductsFragment{
            this.group=group
            return ProductsFragment()
        }
    }

    private lateinit var viewModel: ProductsViewModel
    var productList: MutableLiveData<List<Product>> = MutableLiveData()
    private lateinit var _binding: FragmentProductsBinding
    val binding
        get()=_binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        binding.rvProducts.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(ProductsViewModel::class.java)
        viewModel.set_Group(group)
        viewModel.productList.observe(viewLifecycleOwner){
            binding.rvProducts.adapter=ProductAdapter(it)
        }
        if (MainActivity.AuthStatus.userType == 1){
            binding.fabAppendProduct.visibility = View.VISIBLE
        } else {
            binding.fabAppendProduct.visibility = View.INVISIBLE
        }
        binding.fabAppendProduct.setOnClickListener {
            editProduct(Product().apply { groupID = viewModel.group.id })
        }

        binding.btnSearch.setOnClickListener {
            viewModel.search(binding.etSearch.text.toString())
        }
    }

    private fun deleteDialog(){
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление")
            .setMessage("Вы действительно хотите удалить товар ${viewModel.product?.name ?: ""}?")
            .setPositiveButton("Да"){_, _ ->
                viewModel.deleteProduct()
            }
            .setNegativeButton("Нет", null)
            .setCancelable(true)
            .create()
            .show()
    }

    private fun editProduct(product: Product){
        (requireActivity() as ActivityCallbacks).showFragment(NamesOfFragment.PRODUCT, product)
        (requireActivity() as ActivityCallbacks).newTitle("Группа ${viewModel.group.name}")
    }

    private inner class ProductAdapter(private val items: List<Product>):
        RecyclerView.Adapter<ProductAdapter.ItemHolder>() {
        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ProductAdapter.ItemHolder {
            val view = layoutInflater.inflate(R.layout.element_product_list, parent, false)
            return ItemHolder(view)
        }

        override fun getItemCount(): Int = items.size
        override fun onBindViewHolder(holder: ProductAdapter.ItemHolder, position: Int) {
            holder.bind(viewModel.productList.value!![position])
        }
        private var lastView : View? = null
        private fun updateCurrentView(view: View){
            val ll = lastView?.findViewById<LinearLayout>(R.id.llProductButtons)
            ll?.visibility = View.INVISIBLE
            ll?.layoutParams=ll?.layoutParams.apply { this?.width=1 }

            lastView?.findViewById<ConstraintLayout>(R.id.clProduct)?.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.white)
            )
            view.findViewById<ConstraintLayout>(R.id.clProduct).setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.myBlue)
            )
            view.findViewById<TextView>(R.id.tvProductName).setTextColor(
                ContextCompat.getColor(requireContext(), R.color.white)
            )
            lastView = view
        }

        private fun infoDialog(){
            AlertDialog.Builder(requireContext())
                .setTitle("Полная информация")
                .setMessage("наименование: ${viewModel.product?.name ?: ""} " +
                        "\n\nцена: ${viewModel.product?.price ?: ""} руб." +
                        "\n\nкод товара: ${viewModel.product?.code ?: ""}" +
                        "\n\nдата производства: ${viewModel.product?.prodDate ?: ""}" +
                        "\n\nкраткая информация: ${viewModel.product?.desc ?: ""}" +
                        "\n\nразмеры: ${viewModel.product?.size ?: ""}" +
                        "\n\nстрана производства: ${viewModel.product?.country ?: ""}")
                .setNegativeButton("скрыть", null)
                .setCancelable(true)
                .create()
                .show()
        }

        private inner class ItemHolder(view: View):RecyclerView.ViewHolder(view){
            private lateinit var products: Product

            @SuppressLint("SetTextI18n")
            @OptIn(DelicateCoroutinesApi::class)
            fun bind(products: Product){
                this.products= products
                if (products==viewModel.product)
                    updateCurrentView(itemView)
                val tvProductName = itemView.findViewById<TextView>(R.id.tvProductName)
                tvProductName.text="наименование: " + products.name
                val tvPrice = itemView.findViewById<TextView>(R.id.tvPrice)
                tvPrice.text= "цена: " +products.price.toString() + "руб."
                val tvCode = itemView.findViewById<TextView>(R.id.tvCode)
                tvCode.text= "код: " + products.code.toString()

                tvProductName.setOnLongClickListener {
                    tvProductName.callOnClick()
                    AppRepository.getInstance().typeOfSort = 1
                    viewModel.update_info(AppRepository.getInstance().typeOfSort)
                    true
                }
                tvPrice.setOnLongClickListener{
                    tvPrice.callOnClick()
                    AppRepository.getInstance().typeOfSort = 2
                    viewModel.update_info(AppRepository.getInstance().typeOfSort)
                    true
                }
                tvCode.setOnLongClickListener{
                    tvCode.callOnClick()
                    AppRepository.getInstance().typeOfSort = 3
                    viewModel.update_info(AppRepository.getInstance().typeOfSort)
                    true
                }

                val cl = itemView.findViewById<ConstraintLayout>(R.id.clProduct)
                cl.setOnClickListener {
                    viewModel.setCurrentProduct(products)
                    updateCurrentView(itemView)
                }
                itemView.findViewById<ImageButton>(R.id.ibEditProduct).setOnClickListener{
                    editProduct(products)
                }
                itemView.findViewById<ImageButton>(R.id.ibDeleteProduct).setOnClickListener{
                    deleteDialog()
                }
                itemView.findViewById<ImageButton>(R.id.ibInfo).setOnClickListener {
                    infoDialog()
                }

                if (MainActivity.AuthStatus.userType != 1){
                    itemView.findViewById<ImageButton>(R.id.ibEditProduct).isVisible = false
                    itemView.findViewById<ImageButton>(R.id.ibDeleteProduct).isVisible = false
                }

                val llb = itemView.findViewById<LinearLayout>(R.id.llProductButtons)
                llb.visibility=View.INVISIBLE
                llb?.layoutParams=llb?.layoutParams.apply { this?.width=1 }
                val ib=itemView.findViewById<ImageButton>(R.id.ibInfo)
                ib.visibility=View.INVISIBLE
                cl.setOnLongClickListener{
                    cl.callOnClick()
                    llb.visibility=View.VISIBLE
                    ib.visibility=View.VISIBLE
                    MainScope().
                    launch{
                        val lp= llb?.layoutParams
                        lp?.width= 1
                        val ip=ib.layoutParams
                        ip.width=1
                        while(lp?.width!!<350){
                            lp?.width=lp?.width!!+35
                            llb?.layoutParams=lp
                            ip.width=ip.width+10
                            delay(50)
                        }
                    }
                    true
                }
            }
        }
    }
}
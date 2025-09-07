package com.example.list_4pm2_2425

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.list_4pm2_2425.data.NamesOfFragment
import com.example.list_4pm2_2425.data.Product
import com.example.list_4pm2_2425.fragments.SectionFragment
import com.example.list_4pm2_2425.fragments.GroupFragment
import com.example.list_4pm2_2425.fragments.ProductInfoFragment
import com.example.list_4pm2_2425.interfaces.ActivityCallbacks
import com.example.list_4pm2_2425.app_view_models.GroupViewModel
import com.example.list_4pm2_2425.repository.AppRepository

class MainActivity : AppCompatActivity(), ActivityCallbacks {

    interface Edit {
        fun append()
        fun update()
        fun delete()
    }
    data object AuthStatus{
        var userType: Int = -1
    }

    lateinit var etLogin : EditText
    lateinit var etPwd : EditText
    lateinit var btnAuth : Button
    lateinit var authBrurb : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.fragment_auth)
        etLogin = findViewById(R.id.etLogin)
        etPwd = findViewById(R.id.etPwd)
        btnAuth = findViewById(R.id.btnAuth)
        btnAuth.setOnClickListener(auth)
        authBrurb = findViewById(R.id.authBrurb)
        authBrurb.setOnClickListener(authListener)
        authBrurb.text = "-1"
    }

    val auth = View.OnClickListener {
        btnAuth.error = null
        var errLogin = false
        var errPwd = false
        if (etLogin.text.toString().isBlank()){
            etLogin.error = "Пустой логин!"
            errLogin = true
        } else {
            etPwd.error = null
        }
        if (etPwd.text.toString().isBlank()){
            etPwd.error = "Пустой пароль!"
            errPwd = true
        } else {
            etPwd.error = null
        }
        if (!errLogin && !errPwd) {
            AppRepository.getInstance().login(etLogin.text.toString(), etPwd.text.toString(), authBrurb)
        }
    }
    val authListener = View.OnClickListener {
        AuthStatus.userType = authBrurb.text.toString().toInt()
        if (AuthStatus.userType != -1){
            start()
        } else {
            btnAuth.error = "Неверный логин/пароль!"
        }
    }

    fun start(){
        setContentView(R.layout.activity_main)
        onBackPressedDispatcher.addCallback(this){
            if(supportFragmentManager.backStackEntryCount>0){
                supportFragmentManager.popBackStack()
                when (activeFragment){
                    NamesOfFragment.SECTION->{
                        finish()
                    }
                    NamesOfFragment.GROUP->{
                        activeFragment=NamesOfFragment.SECTION
                    }
                    NamesOfFragment.PRODUCT->{
                        activeFragment=NamesOfFragment.GROUP
                    }
                    else ->{

                    }
                }
                updateMenu(activeFragment)
            }
            else{
                finish()
            }
        }
        showFragment(activeFragment, null)
    }

    var activeFragment: NamesOfFragment = NamesOfFragment.SECTION

    private var _miAppendSection: MenuItem? = null
    private var _miUpdateSection: MenuItem? = null
    private var _miDeleteSection: MenuItem? = null
    private var _miAppendGroup: MenuItem? = null
    private var _miUpdateGroup: MenuItem? = null
    private var _miDeleteGroup: MenuItem? = null

    private val groupViewModel: GroupViewModel by viewModels()

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        _miAppendSection = menu?.findItem(R.id.miNewSection)
        _miUpdateSection = menu?.findItem(R.id.miUpdateSection)
        _miDeleteSection = menu?.findItem(R.id.miDeleteSection)
        _miAppendGroup = menu?.findItem(R.id.miNewGroup)
        _miUpdateGroup = menu?.findItem(R.id.miUpdateGroup)
        _miDeleteGroup = menu?.findItem(R.id.miDeleteGroup)
        updateMenu(activeFragment)
        return true
    }

    private fun updateMenu(fragmentType: NamesOfFragment){
        _miAppendSection?.isVisible = fragmentType==NamesOfFragment.SECTION
        _miUpdateSection?.isVisible = fragmentType==NamesOfFragment.SECTION
        _miDeleteSection?.isVisible = fragmentType==NamesOfFragment.SECTION
        _miAppendGroup?.isVisible = fragmentType==NamesOfFragment.GROUP
        _miUpdateGroup?.isVisible = fragmentType==NamesOfFragment.GROUP
        _miDeleteGroup?.isVisible = fragmentType==NamesOfFragment.GROUP
        if (AuthStatus.userType != 1) {
            _miAppendSection?.isVisible = false
            _miUpdateSection?.isVisible = false
            _miDeleteSection?.isVisible = false
            _miAppendGroup?.isVisible = false
            _miUpdateGroup?.isVisible = false
            _miDeleteGroup?.isVisible = false
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId){
            R.id.miNewSection -> {
                SectionFragment.getInstance().append()
                true
            }
            R.id.miUpdateSection -> {
                SectionFragment.getInstance().update()
                true
            }
            R.id.miDeleteSection -> {
                SectionFragment.getInstance().delete()
                true
            }
            R.id.miNewGroup -> {
                GroupFragment.getInstance().append()
                true
            }
            R.id.miUpdateGroup -> {
                GroupFragment.getInstance().update()
                true
            }
            R.id.miDeleteGroup -> {
                GroupFragment.getInstance().delete()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun newTitle(_title: String) {
        title = _title
    }

    override fun showFragment(fragmentType: NamesOfFragment, product: Product?) {
        when (fragmentType){
            NamesOfFragment.SECTION ->{
                supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.fcvMain, SectionFragment.getInstance())
                    .addToBackStack(null)
                    .commit()
            }
            NamesOfFragment.GROUP ->{
                supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.fcvMain, GroupFragment.newInstance())
                    .addToBackStack(null)
                    .commit()
            }

            NamesOfFragment.PRODUCT -> {
                if(groupViewModel.group != null && product != null){
                    supportFragmentManager
                        .beginTransaction()
                        .replace(R.id.fcvMain, ProductInfoFragment.newInstance(product))
                        .addToBackStack(null)
                        .commit()
                }
            }
        }
        activeFragment=fragmentType
        updateMenu(fragmentType)
    }
}
package ubaya.project.projectnmp

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import ubaya.project.projectnmp.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireActivity().getSharedPreferences("AppSetting", Context.MODE_PRIVATE)
        val isNightMode = sharedPref.getBoolean("NightMode", false)

        binding.switchNightMode.isChecked = isNightMode

        binding.switchNightMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                sharedPref.edit().putBoolean("NightMode", true).apply()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                sharedPref.edit().putBoolean("NightMode", false).apply()
            }
        }

        binding.btnReset.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Reset Friends")
                .setMessage("Yakin hapus semua teman?")
                .setPositiveButton("Ya") { _, _ ->
                    performReset()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun performReset() {
        val url = "http://10.0.2.2/uas_nmp/reset_friends.php"
        val q = Volley.newRequestQueue(context)
        val stringRequest = StringRequest(Request.Method.POST, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) { e.printStackTrace() }
            },
            { Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show() }
        )
        q.add(stringRequest)
    }
}
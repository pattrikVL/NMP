package ubaya.project.projectnmp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import ubaya.project.projectnmp.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private val students = ArrayList<Student>()
    private lateinit var adapter: StudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recHome.layoutManager = LinearLayoutManager(context)

        adapter = StudentAdapter(students, isFriendList = false)
        binding.recHome.adapter = adapter

        updateList()
    }

    override fun onResume() {
        super.onResume()
        updateList()
    }

    private fun updateList() {
        val url = "http://10.0.2.2/uas_nmp/get_all_student.php"

        val q = Volley.newRequestQueue(context)
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")

                        students.clear()

                        for (i in 0 until dataArray.length()) {
                            val stObj = dataArray.getJSONObject(i)
                            val s = Student(
                                stObj.getInt("id"),
                                stObj.getString("nrp"),
                                stObj.getString("nama"),
                                stObj.getString("email"),
                                stObj.getString("program"),
                                stObj.getString("photo_url"),
                                stObj.getString("about_me"),
                                stObj.getString("my_course"),
                                stObj.getString("my_experiences")
                            )
                            students.add(s)
                        }
                        adapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    Log.e("API Error", e.toString())
                }
            },
            { error ->
                Log.e("API Error", error.toString())
                Toast.makeText(context, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
            }
        )
        q.add(stringRequest)
    }
}
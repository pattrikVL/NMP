package ubaya.project.projectnmp

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import ubaya.project.projectnmp.databinding.FragmentMyFriendsBinding

class MyFriendsFragment : Fragment() {
    private lateinit var binding: FragmentMyFriendsBinding
    private val friends = ArrayList<Student>()
    private lateinit var adapter: StudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyFriendsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recMyFriends.layoutManager = LinearLayoutManager(context)

        adapter = StudentAdapter(friends, isFriendList = true)
        binding.recMyFriends.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadFriends()
    }

    private fun loadFriends() {
        val url = "http://10.0.2.2/uas_nmp/get_friends.php"

        val q = Volley.newRequestQueue(context)
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        friends.clear()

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
                            friends.add(s)
                        }
                        adapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    Log.e("API Error", e.toString())
                }
            },
            { error ->
                Log.e("API Error", error.toString())
                Toast.makeText(context, "Gagal memuat daftar teman", Toast.LENGTH_SHORT).show()
            }
        )
        q.add(stringRequest)
    }
}
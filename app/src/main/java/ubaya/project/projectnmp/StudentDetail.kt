package ubaya.project.projectnmp

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import org.json.JSONObject
import ubaya.project.projectnmp.databinding.StudentDetailBinding

class StudentDetail : AppCompatActivity() {
    private lateinit var binding: StudentDetailBinding
    private var currentAboutMe = ""
    private var currentMyCourse = ""
    private var currentMyExperience = ""
    private var studentNrp = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = StudentDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentNrp = intent.getStringExtra("student_nrp").toString()

        val items = arrayOf("About Me", "My Course", "My Experiences")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerInfo.adapter = adapter

        binding.spinnerInfo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> binding.txtDescription.text = currentAboutMe
                    1 -> binding.txtDescription.text = currentMyCourse
                    2 -> binding.txtDescription.text = currentMyExperience
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        disableRadioButtons()
        loadStudentDetail(studentNrp)
        binding.btnRequestFriend.setOnClickListener {
            addFriend(studentNrp)
        }
    }

    private fun loadStudentDetail(nrp: String) {
        val url = "http://10.0.2.2/uas_nmp/get_student_id.php"
        val q = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(Method.POST, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK") {
                        val data = obj.getJSONObject("data")
                        val isFriend = obj.getBoolean("is_friend") // Status pertemanan

                        binding.txtNama.text = data.getString("nama")
                        binding.txtNRP.text = data.getString("nrp")
                        binding.txtEmail.text = data.getString("email")

                        Picasso.get().load(data.getString("photo_url")).into(binding.imgStudent)

                        currentAboutMe = data.getString("about_me")
                        currentMyCourse = data.getString("my_course")
                        currentMyExperience = data.getString("my_experiences")

                        binding.spinnerInfo.setSelection(0)
                        binding.txtDescription.text = currentAboutMe

                        val program = data.getString("program")
                        when (program) {
                            "DSAI" -> binding.radioDSAI.isChecked = true
                            "NCS" -> binding.radioNCS.isChecked = true
                            "IMES" -> binding.radioIMES.isChecked = true
                            "DMT" -> binding.radioDMT.isChecked = true
                            "GD" -> binding.radioGD.isChecked = true
                        }

                        if (isFriend) {
                            binding.btnRequestFriend.isEnabled = false
                            binding.btnRequestFriend.text = "Already Friends"
                        } else {
                            binding.btnRequestFriend.isEnabled = true
                            binding.btnRequestFriend.text = "Request Friend"
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error -> error.printStackTrace() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["nrp"] = nrp
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun addFriend(nrp: String) {
        val url = "http://10.0.2.2/uas_nmp/insert_friend.php"
        val q = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(Method.POST, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK") {
                        val totalFriends = obj.getInt("total_friends")
                        val nama = binding.txtNama.text.toString()

                        AlertDialog.Builder(this)
                            .setTitle("Friend Request")
                            .setMessage("Sukses tambah $nama sebagai friend.\nFriend anda sekarang adalah $totalFriends.")
                            .setPositiveButton("OK") { dialog, _ ->

                                binding.btnRequestFriend.isEnabled = false
                                binding.btnRequestFriend.text = "Already Friends"
                                dialog.dismiss()
                            }
                            .show()
                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { error -> error.printStackTrace() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["nrp"] = nrp
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun disableRadioButtons() {
        binding.radioDSAI.isClickable = false
        binding.radioNCS.isClickable = false
        binding.radioIMES.isClickable = false
        binding.radioDMT.isClickable = false
        binding.radioGD.isClickable = false
    }
}
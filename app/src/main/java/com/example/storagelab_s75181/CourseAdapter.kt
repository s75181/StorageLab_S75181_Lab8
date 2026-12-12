package com.example.storagelab_s75181

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CourseAdapter(
    private val onDelete: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    private var courses = listOf<Course>()

    class CourseViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val code: TextView = view.findViewById(R.id.tvCourseCode)
        val details: TextView =
            view.findViewById(R.id.tvCourseDetails)
        val delete: Button =
            view.findViewById(R.id.btnDeleteCourse)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CourseViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)

        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: CourseViewHolder,
        position: Int
    ) {
        val course = courses[position]

        holder.code.text = "${course.code} - ${course.title}"

        holder.details.text =
            "${course.credit} Credits | Lecturer: ${course.lecturer}"

        holder.delete.setOnClickListener {
            onDelete(course)
        }
    }

    override fun getItemCount(): Int = courses.size

    fun updateCourses(newCourses: List<Course>) {
        courses = newCourses
        notifyDataSetChanged()
    }
}

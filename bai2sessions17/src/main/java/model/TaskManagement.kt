package model

import utils.DatabaseConnection
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Types

// Thêm package declaration

class TaskManagement {
    // Thêm công việc mới
    fun addTask(taskName: String?, status: String?) {
        val sql = "{call add_task(?, ?)}"

        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareCall(sql).use { cstmt ->
                    cstmt.setString(1, taskName)
                    cstmt.setString(2, status)
                    cstmt.execute()
                    println(" Thêm công việc thành công!")
                }
            }
        } catch (e: SQLException) {
            println("Lỗi khi thêm công việc: " + e.message)
        }
    }

    // Liệt kê tất cả công việc
    fun listTasks(): MutableList<Task?> {
        val tasks: MutableList<Task?> = ArrayList<Task?>()
        val sql = "{call list_tasks(?)}"

        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareCall(sql).use { cstmt ->
                    cstmt.registerOutParameter(1, Types.REF_CURSOR)
                    cstmt.execute()

                    cstmt.getObject(1) as ResultSet.use { rs ->
                    while (rs.next()) {
                        val task = Task(
                            rs.getInt("id"),
                            rs.getString("task_name"),
                            rs.getString("status")
                        )
                        tasks.add(task)
                    }
                }
                }
            }
        } catch (e: SQLException) {
            println(" Lỗi khi lấy danh sách công việc: " + e.message)
        }

        return tasks
    }

    // Cập nhật trạng thái công việc
    fun updateTaskStatus(taskId: Int, status: String?) {
        val sql = "{call update_task_status(?, ?)}"

        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareCall(sql).use { cstmt ->
                    cstmt.setInt(1, taskId)
                    cstmt.setString(2, status)
                    val affectedRows = cstmt.executeUpdate()
                    if (affectedRows > 0) {
                        println(" Cập nhật trạng thái thành công!")
                    } else {
                        println("️ Không tìm thấy công việc với ID: " + taskId)
                    }
                }
            }
        } catch (e: SQLException) {
            println(" Lỗi khi cập nhật trạng thái: " + e.message)
        }
    }

    // Xóa công việc
    fun deleteTask(taskId: Int) {
        val sql = "{call delete_task(?)}"

        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareCall(sql).use { cstmt ->
                    cstmt.setInt(1, taskId)
                    val affectedRows = cstmt.executeUpdate()
                    if (affectedRows > 0) {
                        println(" Xóa công việc thành công!")
                    } else {
                        println(" Không tìm thấy công việc với ID: " + taskId)
                    }
                }
            }
        } catch (e: SQLException) {
            println(" Lỗi khi xóa công việc: " + e.message)
        }
    }

    // Tìm kiếm công việc theo tên
    fun searchTaskByName(keyword: String?): MutableList<Task?> {
        val tasks: MutableList<Task?> = ArrayList<Task?>()
        val sql = "{call search_task_by_name(?, ?)}"

        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareCall(sql).use { cstmt ->
                    cstmt.setString(1, keyword)
                    cstmt.registerOutParameter(2, Types.REF_CURSOR)
                    cstmt.execute()

                    cstmt.getObject(2) as ResultSet.use { rs ->
                    while (rs.next()) {
                        val task = Task(
                            rs.getInt("id"),
                            rs.getString("task_name"),
                            rs.getString("status")
                        )
                        tasks.add(task)
                    }
                }
                }
            }
        } catch (e: SQLException) {
            println(" Lỗi khi tìm kiếm công việc: " + e.message)
        }

        return tasks
    }

    val taskStatistics: TaskStatistics
        // Thống kê công việc
        get() {
            val sql = "{call task_statistics(?)}"

            try {
                DatabaseConnection.getConnection().use { conn ->
                    conn.prepareCall(sql).use { cstmt ->
                        cstmt.registerOutParameter(1, Types.REF_CURSOR)
                        cstmt.execute()

                        cstmt.getObject(1) as ResultSet.use { rs ->
                        if (rs.next()) {
                            return TaskStatistics(
                                rs.getInt("total_tasks"),
                                rs.getInt("completed_tasks"),
                                rs.getInt("pending_tasks")
                            )
                        }
                    }
                    }
                }
            } catch (e: SQLException) {
                println(" Lỗi khi thống kê: " + e.message)
            }

            return TaskStatistics(0, 0, 0)
        }
}
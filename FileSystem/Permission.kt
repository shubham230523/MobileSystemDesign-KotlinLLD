enum class Permission { READ, WRITE, DELETE }

data class User(val name: String, val permissions: Set<Permission>)
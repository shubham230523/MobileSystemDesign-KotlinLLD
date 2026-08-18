class FileSystemProxy(
    private val realComponent: FileSystemComponent, 
    private val currentUser: User
): FileSystemComponent(realComponent.name) {
    override fun getSize(): Long {
        return if(currentUser.permissions.contains(Permission.READ)) {
            realComponent.getSize()
        } else {
            println("Access Denied: ${currentUser.name} cannot read ${realComponent.name}")
            0L
        }
    }

    override fun delete() {
        if(currentUser.permissions.contains(Permission.DELETE)) {
            realComponent.delete()
        } else {
            println("Access denied: ${currentUser.name} cannot delete ${realComponent.name}")
        }
    }
}
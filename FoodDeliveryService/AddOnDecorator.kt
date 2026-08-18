class AddOnDecorator(
    private val component: MenuComponent, 
    private val addOnName: String, 
    private val addOnPrice: Double
): MenuComponent {
    override fun getName() = "${component.getName()} + $addOnName"
    override fun getPrice() = component.getPrice() + addOnPrice
    override fun getDescription() = component.getDescription()
}
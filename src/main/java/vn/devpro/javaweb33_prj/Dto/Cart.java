package vn.devpro.javaweb33_prj.Dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {
   private List<CartItem> items= new ArrayList<CartItem>();

   public List<CartItem> getItems() {
	return items;
   }

   public void setItems(List<CartItem> items) {
	this.items = items;
   }
   
   public int findById(Integer productId) {
	   for(int i=0; i< this.items.size(); i++) {
		   if(this.items.get(i).getProductId() == productId) {
			   return i;
		   }
	   }
	   return -1;
   }
   public BigDecimal getTotalCartPrice() {
	   BigDecimal total = BigDecimal.ZERO;
	   for(CartItem item : this.items) {
		   total= total.add(item.getTotalPrice());
	   }
	   return total;
   }
   public int getTotalProducts() {
	   int total=0;
	   for(CartItem item : this.items) {
		   total+= item.getQuantity();
	   }
	   return total;
   }
}

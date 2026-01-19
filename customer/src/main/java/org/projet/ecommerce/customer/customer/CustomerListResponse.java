package org.projet.ecommerce.customer.customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerListResponse {
    private List<CustomerResponse> customers;
}

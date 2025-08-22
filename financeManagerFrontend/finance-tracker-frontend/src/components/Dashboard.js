import React, { useEffect, useState } from "react";
import { getTransactions, addTransaction } from "../api";

function Dashboard() {
  const [transactions, setTransactions] = useState([]);
  const [formData, setFormData] = useState({
    type: "EXPENSE",
    category: "",
    amount: ""
  });

  useEffect(() => {
    fetchTransactions();
  }, []);

  const fetchTransactions = async () => {
    try {
      const res = await getTransactions();
      setTransactions(res.data);
    } catch (err) {
      console.error("Error fetching transactions:", err);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    try {
      await addTransaction({
        ...formData,
        amount: Number(formData.amount)  // ✅ ensure numeric
      });
      setFormData({ type: "EXPENSE", category: "", amount: "" }); // reset
      fetchTransactions();
    } catch (err) {
      console.error("Error adding transaction:", err);
    }
  };

  return (
    <div>
      <h1>My Transactions</h1>

      {/* Add Transaction Form */}
      <form onSubmit={handleAdd}>
        <select name="type" value={formData.type} onChange={handleChange}>
          <option value="EXPENSE">Expense</option>
          <option value="INCOME">Income</option>
        </select>
        <input
          type="text"
          name="category"
          placeholder="Category"
          value={formData.category}
          onChange={handleChange}
          required
        />
        <input
          type="number"
          name="amount"
          placeholder="Amount"
          value={formData.amount}
          onChange={handleChange}
          required
        />
        <button type="submit">Add Transaction</button>
      </form>

      {/* Transactions List */}
      <ul>
        {transactions.map((t) => (
          <li key={t.id}>
            {t.type} - {t.category} - ₹{t.amount}
          </li>
        ))}
      </ul>
    </div>
  );
}

export default Dashboard;

import React, { useState } from "react";
import api from "../api";

function AddTransaction() {
  const [amount, setAmount] = useState("");
  const [category, setCategory] = useState("");
  const [type, setType] = useState("EXPENSE");
  const [date, setDate] = useState("");
  const [description, setDescription] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();

    // basic frontend validation
    if (!date) return alert("Please select a date");
    if (!category) return alert("Please enter category");
    if (!amount || Number(amount) <= 0) return alert("Please enter a valid amount");

    try {
      // ensure amount is numeric and date is yyyy-MM-dd
      const payload = {
        type,                                // "INCOME" or "EXPENSE"
        amount: Number(amount),              // send number, not string
        category,
        date: date,                          // date input already gives yyyy-MM-dd
        description
      };

      await api.post("/transactions", payload);
      alert("Transaction added!");
      setAmount("");
      setCategory("");
      setDate("");
      setDescription("");
    } catch (err) {
      console.error("Failed to add transaction", err);
      alert("Failed to add transaction: " + (err.response?.data || err.message));
    }
  };

  return (
    <div>
      <h2>Add Transaction</h2>
      <form onSubmit={handleSubmit}>
        <input
          type="number"
          placeholder="Amount"
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          required
          step="0.01"
        />
        <br />
        <input
          type="text"
          placeholder="Category"
          value={category}
          onChange={(e) => setCategory(e.target.value)}
          required
        />
        <br />
        <select value={type} onChange={(e) => setType(e.target.value)}>
          <option value="INCOME">Income</option>
          <option value="EXPENSE">Expense</option>
        </select>
        <br />

        {/* date input gives yyyy-MM-dd format */}
        <input
          type="date"
          value={date}
          onChange={(e) => setDate(e.target.value)}
          required
        />
        <br />

        <input
          type="text"
          placeholder="Description (optional)"
          value={description}
          onChange={(e) => setDescription(e.target.value)}
        />
        <br />

        <button type="submit">Add</button>
      </form>
    </div>
  );
}

export default AddTransaction;

import React, { useEffect, useState } from "react";
import api from "../api";
import { PieChart, Pie, Cell, Tooltip, BarChart, Bar, XAxis, YAxis } from "recharts";

function Analytics() {
  const [categoryData, setCategoryData] = useState([]);
  const [monthlyData, setMonthlyData] = useState([]);
  const COLORS = ["#0088FE", "#00C49F", "#FFBB28", "#FF8042"];

  useEffect(() => {
    async function fetchData() {
      const catRes = await api.get("/analytics/category");
      setCategoryData(Object.entries(catRes.data).map(([name, value]) => ({ name, value })));

      const monRes = await api.get("/analytics/monthly");
      setMonthlyData(Object.entries(monRes.data).map(([name, value]) => ({ name, value })));
    }
    fetchData();
  }, []);

  return (
    <div>
      <h2>Analytics</h2>

      <h3>Category Breakdown</h3>
      <PieChart width={400} height={300}>
        <Pie data={categoryData} dataKey="value" nameKey="name" outerRadius={100}>
          {categoryData.map((entry, index) => (
            <Cell key={index} fill={COLORS[index % COLORS.length]} />
          ))}
        </Pie>
        <Tooltip />
      </PieChart>

      <h3>Monthly Summary</h3>
      <BarChart width={500} height={300} data={monthlyData}>
        <XAxis dataKey="name" />
        <YAxis />
        <Tooltip />
        <Bar dataKey="value" fill="#8884d8" />
      </BarChart>
    </div>
  );
}

export default Analytics;

import React from "react";
import { Table } from "reactstrap";

export default function RankingTable({ ranking }) {
    return (
        <Table striped>
            <thead>
                <tr>
                    <th>Position</th>
                    <th>Student</th>
                    <th>Points</th>
                </tr>
            </thead>
            <tbody>
                {ranking.map((entry, index) => (
                    <tr key={entry.member.id}>
                        <td>{index + 1}</td>
                        <td>{entry.member.username}</td>
                        <td>{entry.points}</td>
                    </tr>
                ))}
            </tbody>
        </Table>
    );
}

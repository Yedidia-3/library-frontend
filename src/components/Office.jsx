import React, { useEffect, useState } from 'react';
import axios from 'axios';
import LibraryButton from './LibraryButton';
import LibraryHeader from './LibraryHeader';

function Office() {
    const [offices, setOffices] = useState([]);
    const [search, setSearch] = useState("");

    useEffect(() => {
        loadOffices();
    }, []);

    async function loadOffices() {
        try {
            const response = await axios.get("http://localhost:8082/api/offices/all");
            setOffices(response.data);
        } catch (error) {
            alert("Could not load offices");
            console.error(error);
        }
    }

    async function deleteOffice(officeNumber) {
        try {
            const response = await axios.delete(
                `http://localhost:8082/api/offices/delete/number/${officeNumber}`
            );
            if (response.status === 200) {
                alert("Office deleted successfully!");
                loadOffices();
            }
        } catch (error) {
            const message = error.response?.data;
            alert(typeof message === "string" ? message : "Office was not deleted!");
            console.error(error);
        }
    }

    const term = search.trim().toLowerCase();
    const visibleOffices = offices.filter((office) => {
        if (term === "") {
            return true;
        }
        return (
            office.name.toLowerCase().includes(term) ||
            String(office.officeNumber).includes(term) ||
            String(office.id).toLowerCase().includes(term)
        );
    });

    return (
        <div className="office-page">
            <LibraryHeader />
            <h1>Offices</h1>
            <div className="neo-panel office-search">
                <label htmlFor="office-search">Search</label>
                <input
                    id="office-search"
                    type="text"
                    placeholder="Search by office name or number"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />
            </div>
            <div className="neo-panel">
                <table className="office-table">
                    <thead>
                        <tr>
                            <th>Office name</th>
                            <th>Office number</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        {visibleOffices.map((office) => (
                            <tr key={office.id}>
                                <td>{office.name}</td>
                                <td>{office.officeNumber}</td>
                                <td className="office-actions">
                                    <LibraryButton buttonLabel="Update" buttonAction={() => {}} />
                                    <LibraryButton
                                        buttonLabel="Delete"
                                        buttonAction={() => deleteOffice(office.officeNumber)}
                                    />
                                </td>
                            </tr>
                        ))}
                        {visibleOffices.length === 0 && (
                            <tr>
                                <td colSpan="3">No offices found</td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
}

export default Office;

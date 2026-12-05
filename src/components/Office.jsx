import { useEffect, useState } from 'react';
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

    const cellClass = "border-4 border-navy px-3 py-3 font-bold text-ink";

    return (
        <div className="px-4 py-8">
            <LibraryHeader />
            <h1 className="my-8 text-center text-5xl font-black uppercase text-ink">Offices</h1>
            <div className="mx-auto mb-6 max-w-4xl border-4 border-navy bg-white p-5 shadow-[8px_8px_0_0_#1e3e6d]">
                <label className="mb-2 block text-sm font-black uppercase text-navy" htmlFor="office-search">Search</label>
                <input
                    id="office-search"
                    type="text"
                    className="w-full border-4 border-navy bg-white px-3 py-2 font-bold text-ink outline-none"
                    placeholder="Search by office name or number"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />
            </div>
            <div className="mx-auto max-w-4xl overflow-x-auto border-4 border-navy bg-white shadow-[8px_8px_0_0_#1e3e6d]">
                <table className="w-full border-collapse text-left">
                    <thead>
                        <tr className="bg-ink text-white">
                            <th className="border-4 border-navy px-3 py-2 font-black uppercase">Office name</th>
                            <th className="border-4 border-navy px-3 py-2 font-black uppercase">Office number</th>
                            <th className="border-4 border-navy px-3 py-2 font-black uppercase">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        {visibleOffices.map((office) => (
                            <tr key={office.id}>
                                <td className={cellClass}>{office.name}</td>
                                <td className={cellClass}>{office.officeNumber}</td>
                                <td className={`${cellClass} flex flex-wrap gap-3`}>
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
                                <td className={cellClass} colSpan="3">No offices found</td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
}

export default Office;

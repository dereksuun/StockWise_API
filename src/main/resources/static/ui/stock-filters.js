(() => {
    const toText = (value) => (value ?? "").toString().trim().toLowerCase();

    function applyFilters() {
        const table = document.querySelector("[data-stock-table]");
        if (!table) {
            return;
        }

        const rows = Array.from(table.querySelectorAll("tbody tr[data-movement-row]"));
        const summary = document.getElementById("filterSummary");
        const emptyByFilter = document.querySelector("[data-stock-empty-filter]");

        const filterMovementId = toText(document.getElementById("filterMovementId")?.value);
        const filterProductId = toText(document.getElementById("filterProductId")?.value);
        const filterWhen = toText(document.getElementById("filterWhen")?.value);
        const filterType = toText(document.getElementById("filterType")?.value);
        const filterQtyMinRaw = document.getElementById("filterQtyMin")?.value;
        const filterQtyMaxRaw = document.getElementById("filterQtyMax")?.value;
        const filterReason = toText(document.getElementById("filterReason")?.value);

        const hasQtyMin = filterQtyMinRaw !== "";
        const hasQtyMax = filterQtyMaxRaw !== "";
        const qtyMin = hasQtyMin ? Number(filterQtyMinRaw) : null;
        const qtyMax = hasQtyMax ? Number(filterQtyMaxRaw) : null;

        let visibleCount = 0;
        rows.forEach((row) => {
            const movementId = toText(row.dataset.movementId);
            const productId = toText(row.dataset.productId);
            const whenText = toText(row.dataset.when);
            const typeText = toText(row.dataset.type);
            const reasonText = toText(row.dataset.reason);
            const quantity = Number(row.dataset.quantity);

            const matches =
                (filterMovementId === "" || movementId.includes(filterMovementId)) &&
                (filterProductId === "" || productId.includes(filterProductId)) &&
                (filterWhen === "" || whenText.includes(filterWhen)) &&
                (filterType === "" || typeText === filterType) &&
                (!hasQtyMin || quantity >= qtyMin) &&
                (!hasQtyMax || quantity <= qtyMax) &&
                (filterReason === "" || reasonText.includes(filterReason));

            row.hidden = !matches;
            if (matches) {
                visibleCount += 1;
            }
        });

        if (summary) {
            summary.textContent = `Exibindo ${visibleCount} de ${rows.length} movimentacoes.`;
        }

        if (emptyByFilter) {
            emptyByFilter.hidden = visibleCount !== 0 || rows.length === 0;
        }
    }

    function clearFilters() {
        const filterIds = [
            "filterMovementId",
            "filterProductId",
            "filterWhen",
            "filterType",
            "filterQtyMin",
            "filterQtyMax",
            "filterReason"
        ];

        filterIds.forEach((id) => {
            const input = document.getElementById(id);
            if (!input) {
                return;
            }
            input.value = "";
        });

        applyFilters();
    }

    document.addEventListener("DOMContentLoaded", () => {
        const table = document.querySelector("[data-stock-table]");
        if (!table) {
            return;
        }

        [
            "filterMovementId",
            "filterProductId",
            "filterWhen",
            "filterType",
            "filterQtyMin",
            "filterQtyMax",
            "filterReason"
        ].forEach((id) => {
            const input = document.getElementById(id);
            if (!input) {
                return;
            }
            input.addEventListener("input", applyFilters);
            input.addEventListener("change", applyFilters);
        });

        const clearButton = document.getElementById("clearMovementFilters");
        if (clearButton) {
            clearButton.addEventListener("click", clearFilters);
        }

        applyFilters();
    });
})();

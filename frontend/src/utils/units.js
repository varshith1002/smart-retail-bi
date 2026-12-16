// Small grocery unit helpers shared by Products, Sales and the bill popup.

export const UNIT_OPTIONS = [
  { value: "UNIT", label: "Unit (piece)", short: "pc" },
  { value: "KG", label: "Kilogram (kg)", short: "kg" },
  { value: "LITRE", label: "Litre (L)", short: "L" },
];

export const SALE_UNITS = {
  UNIT: [{ value: "UNIT", label: "Unit", short: "pc" }],
  KG: [
    { value: "KG", label: "kg", short: "kg" },
    { value: "G", label: "g", short: "g" },
  ],
  LITRE: [
    { value: "LITRE", label: "L", short: "L" },
    { value: "ML", label: "ml", short: "ml" },
  ],
};

export function baseUnitOf(product) {
  return product?.unitType || "UNIT";
}

export function unitLabel(unit) {
  const all = [
    ...UNIT_OPTIONS,
    ...SALE_UNITS.KG,
    ...SALE_UNITS.LITRE,
  ];
  return all.find((u) => u.value === unit)?.short || unit || "pc";
}

export function saleUnitsFor(product) {
  return SALE_UNITS[baseUnitOf(product)] || SALE_UNITS.UNIT;
}

export function toBaseQuantity(quantity, unit) {
  const value = Number(quantity || 0);
  if (unit === "G" || unit === "ML") return value / 1000;
  return value;
}

export function toDisplayQuantity(baseQuantity, unit) {
  const value = Number(baseQuantity || 0);
  return (unit === "G" || unit === "ML") ? value * 1000 : value;
}

export function formatQuantity(value, unit) {
  const number = Number(value || 0);
  const text = Number.isInteger(number)
    ? String(number)
    : number.toFixed(3).replace(/0+$/, "").replace(/\.$/, "");
  return `${text} ${unitLabel(unit)}`;
}

export function formatNumber(value) {
  const number = Number(value || 0);
  return Number.isInteger(number) ? String(number) : number.toFixed(2).replace(/0+$/, "").replace(/\.$/, "");
}

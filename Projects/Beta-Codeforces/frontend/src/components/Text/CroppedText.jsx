import React from "react";

const defaultMax = 50;

const CroppedText = ({text}) => {
    let cropped = text.slice(0, Math.min(defaultMax, text.length));
    if (text.length > defaultMax) {
        cropped += "...";
    }

    return (
        <>
            {cropped.split(/\n+/).map((t) => <p>{t}</p>)}
        </>
    );
};

export default CroppedText;

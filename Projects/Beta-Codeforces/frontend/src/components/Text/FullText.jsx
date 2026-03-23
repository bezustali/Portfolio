import React from "react";

const FullText = ({text}) => {
    return (<>{text.split(/\n+/).map((t) => <p>{t}</p>)}</>)
};

export default FullText;
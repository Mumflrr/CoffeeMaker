import React, { useEffect, useState } from 'react'
import { listRecipes } from '../services/RecipesService'

/** Provides functionality to make a recipe, pay for it, and receive change.*/
const ListRecipesComponent = () => {

    const [recipes, setRecipes] = useState([])
    const [amtPaid, setAmtPaid] = useState([])
    const [change, setChange] = useState([])

    useEffect(() => {
        getAllRecipes()
    }, [])

    function getAllRecipes() {
        listRecipes().then((response) => {
            setRecipes(response.data)
        }).catch(error => {
            console.error(error)
        })
    }

    function makeRecipe(name, amtPaid) {
		e.preventDefault()
        console.log(name, amtPaid)

		if (validateForm()) {
	        makeRecipe(name, amtPaid).then((response) => {
	            getAllRecipes()
	            setAmtPaid(0)
	            setChange(response.data)
	        }).catch(error => {
	            console.error(error)
	            if (error.response.status == 409) {
	                errorsCopy.general = "Insufficient funds to pay."
	            } 
	            if (error.response.status == 400) {
	                errorsCopy.general = "Insufficient inventory."
	            }
	        })
		}
    }

    function validateForm() {
        let valid = true

        if (amtPaid < 0) {
            errorsCopy.general = "Amount paid must be a positive integer."
        }

        return valid
    }

    return (
        <div className="container">
            <h2 className="text-center">List of Recipes</h2>
            <br /><br />
            <div className="card-body">
                <form>
                    <div className="form-group mb-2">
                        <label className="form-label">Amount Paid</label>
                        <input
                            type="text"
                            name="amtPaid"
                            placeholder="How much are you paying?"
                            value={amtPaid}
                            onChange={(e) => setAmtPaid(e.target.value)}
                            className={`form-control `}
                        >
                        </input>
                        <label className="form-label">Change: {change}</label>
                    </div>
                </form>
            </div>

            <table className="table table-striped table-bordered">
                <thead>
                    <tr>
                        <th>Recipe Name</th>
                        <th>Recipe Price</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {
                        recipes.map(recipe => 
                        <tr key={recipe.id}>
                            <td>{recipe.name}</td>
                            <td>{recipe.price}</td>
                            <td>
                                <button className="btn btn-primary" onClick={() => makeRecipe(recipe.name, amtPaid)}
                                    style={{marginLeft: '10px'}}
                                >Make Recipe</button>
                            </td>
                        </tr>)
                    }
                </tbody>
            </table>
        </div>
    )

}

export default ListRecipesComponent